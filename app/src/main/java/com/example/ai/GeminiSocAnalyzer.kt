package com.example.ai

import android.util.Log
import com.example.model.MonitoringStation
import com.example.model.SocDashboardState
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiSocAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiSocAnalyzer {

    private val socSystemInstruction = content {
        text(
            """
            You are SIGNAL SHIELD AI, an enterprise telecommunications and network operations center (NOC/SOC) telemetry analyst.
            Analyze simulated communication station metrics (signal strength dBm, availability %, latency ms, packet loss %, active links) clearly and concisely.
            Important safety rules:
            - All monitoring metrics represent synthetic DEMO DATA for civilian enterprise communication infrastructure.
            - Never claim simulated readings are real-world military intelligence or track people/targets.
            - Provide structured, actionable network engineering insights (Health Assessment, Probable Cause, Recommended Remediation).
            Keep responses crisp, technical, and easy to scan in a dark SOC mobile/tablet interface.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = socSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun streamWithFallback(prompt: String): Flow<String> = flow {
        val accumulated = StringBuilder()
        var succeeded = false

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient primary model failure", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }

        if (!succeeded) {
            val fallbackBuffer = StringBuilder()
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        fallbackBuffer.append(delta)
                        emit(fallbackBuffer.toString())
                    }
                }
            }
            if (fallbackBuffer.isEmpty()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
        } else if (accumulated.isEmpty()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
    }

    fun analyzeStationStream(station: MonitoringStation): Flow<String> {
        val recentTrend = station.history.takeLast(6).joinToString(" | ") { pt ->
            "${pt.timestampLabel}: avail=${"%.1f".format(pt.availabilityPercent)}%, sig=${pt.signalStrengthDbm.toInt()}dBm, lat=${pt.latencyMs.toInt()}ms, loss=${"%.2f".format(pt.packetLossPercent)}%"
        }
        val prompt = """
            Analyze this synthetic DEMO DATA telemetry for monitoring station ${station.id} (${station.name}, ${station.region}):
            - Coordinates: ${station.latitude}, ${station.longitude}
            - Status: ${station.status.label}
            - Availability: ${"%.1f".format(station.availabilityPercent)}%
            - Signal Strength: ${station.signalStrengthDbm.toInt()} dBm
            - Latency: ${station.latencyMs.toInt()} ms
            - Packet Loss: ${"%.2f".format(station.packetLossPercent)}%
            - Active Connections: ${station.activeConnections}
            - Bandwidth: ${"%.1f".format(station.bandwidthMbps)} Mbps
            - Recent Trend: $recentTrend

            Provide:
            1. Diagnostic Summary (2 sentences)
            2. Root-Cause Hypotheses (2 bullet points)
            3. Recommended Network Actions (3 concise bullet points)
        """.trimIndent()
        return streamWithFallback(prompt)
    }

    fun analyzeTelemetryPromptStream(
        dashboardState: SocDashboardState,
        userQuestion: String,
        uploadedTelemetrySnippet: String? = null
    ): Flow<String> {
        val stationDigest = dashboardState.stations.joinToString("\n") { s ->
            "- ${s.id} (${s.name}): status=${s.status.label}, avail=${"%.1f".format(s.availabilityPercent)}%, sig=${s.signalStrengthDbm.toInt()}dBm, lat=${s.latencyMs.toInt()}ms, loss=${"%.2f".format(s.packetLossPercent)}%"
        }
        val activeAlerts = dashboardState.alerts.take(5).joinToString("\n") { a ->
            "- [${a.severity.label}] ${a.stationId}: ${a.title} (${a.timestamp})"
        }
        val uploadedSection = if (!uploadedTelemetrySnippet.isNullOrBlank()) {
            "\nUploaded Dataset Snippet:\n${uploadedTelemetrySnippet.take(3500)}\n"
        } else {
            ""
        }

        val prompt = """
            Current Synthetic SOC Snapshot (${dashboardState.lastTickTimestamp} - DEMO DATA):
            - Active Stations: ${dashboardState.activeStationsCount}/${dashboardState.stations.size}
            - Average Availability: ${"%.1f".format(dashboardState.averageAvailability)}%
            - System Health Score: ${"%.1f".format(dashboardState.systemHealthScore)}%
            - Total Connections: ${dashboardState.totalActiveConnections}

            Stations:
            $stationDigest

            Recent Alerts:
            $activeAlerts
            $uploadedSection
            Operator Request: $userQuestion
        """.trimIndent()
        return streamWithFallback(prompt)
    }
}
