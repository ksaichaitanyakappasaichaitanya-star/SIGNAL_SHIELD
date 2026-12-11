package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiSocAnalyzer
import com.example.data.CsvExportHelper
import com.example.data.ReportType
import com.example.data.SettingsRepository
import com.example.data.SocTelemetryGenerator
import com.example.model.AiResponseState
import com.example.model.AlertSeverity
import com.example.model.IncidentStatus
import com.example.model.IntelligenceFeedItem
import com.example.model.MapLayerConfig
import com.example.model.NavSection
import com.example.model.SocDashboardState
import com.example.model.SocIncident
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private const val TAG = "SignalShieldVM"

class SignalShieldViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val geminiAnalyzer = GeminiSocAnalyzer()

    private val _dashboardState = MutableStateFlow(SocTelemetryGenerator.createInitialState())
    val dashboardState: StateFlow<SocDashboardState> = _dashboardState.asStateFlow()

    private val _currentSection = MutableStateFlow(NavSection.OVERVIEW)
    val currentSection: StateFlow<NavSection> = _currentSection.asStateFlow()

    private val _stationAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val stationAiState: StateFlow<AiResponseState> = _stationAiState.asStateFlow()

    private val _aiIntelState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiIntelState: StateFlow<AiResponseState> = _aiIntelState.asStateFlow()

    private val _reportAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val reportAiState: StateFlow<AiResponseState> = _reportAiState.asStateFlow()

    private val _uploadedDataLabel = MutableStateFlow<String?>(null)
    val uploadedDataLabel: StateFlow<String?> = _uploadedDataLabel.asStateFlow()

    private val _uploadedDataContent = MutableStateFlow<String?>(null)
    val uploadedDataContent: StateFlow<String?> = _uploadedDataContent.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _mapFocusTrigger = MutableStateFlow(0)
    val mapFocusTrigger: StateFlow<Int> = _mapFocusTrigger.asStateFlow()

    private var stationAiJob: Job? = null
    private var aiIntelJob: Job? = null
    private var reportAiJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { loadedSettings ->
                _dashboardState.update { state ->
                    state.copy(
                        settings = loadedSettings,
                        nextTickInSeconds = loadedSettings.updateIntervalSeconds.coerceIn(2, 15),
                        mapLayers = state.mapLayers.copy(
                            darkTacticalTiles = loadedSettings.darkMapTilesDefault
                        )
                    )
                }
            }
        }

        // 1-second live clock + synchronized telemetry simulation loop
        viewModelScope.launch {
            var elapsedSinceLastTick = 0
            while (true) {
                delay(1_000L)
                val current = _dashboardState.value
                val nowMs = System.currentTimeMillis()
                val intervalSec = current.settings.updateIntervalSeconds.coerceIn(2, 15)

                if (current.settings.liveSimulationEnabled) {
                    elapsedSinceLastTick += 1
                    if (elapsedSinceLastTick >= intervalSec) {
                        elapsedSinceLastTick = 0
                        _dashboardState.update { state ->
                            val stepped = SocTelemetryGenerator.stepSimulation(state)
                            SocTelemetryGenerator.withLiveClock(
                                state = stepped,
                                nowMs = nowMs,
                                nextTickInSeconds = intervalSec
                            )
                        }
                    } else {
                        val remaining = (intervalSec - elapsedSinceLastTick).coerceAtLeast(1)
                        _dashboardState.update { state ->
                            SocTelemetryGenerator.withLiveClock(
                                state = state,
                                nowMs = nowMs,
                                nextTickInSeconds = remaining
                            )
                        }
                    }
                } else {
                    elapsedSinceLastTick = 0
                    _dashboardState.update { state ->
                        SocTelemetryGenerator.withLiveClock(
                            state = state,
                            nowMs = nowMs,
                            nextTickInSeconds = intervalSec
                        )
                    }
                }
            }
        }
    }

    fun navigateTo(section: NavSection) {
        _currentSection.value = section
    }

    fun selectStation(stationId: String?, requestMapFocus: Boolean = false) {
        _dashboardState.update { it.copy(selectedStationId = stationId) }
        _stationAiState.value = AiResponseState.Idle
        if (requestMapFocus && stationId != null) {
            _mapFocusTrigger.value += 1
        }
    }

    fun updateMapLayers(transform: (MapLayerConfig) -> MapLayerConfig) {
        _dashboardState.update { state ->
            state.copy(mapLayers = transform(state.mapLayers))
        }
    }

    fun setAlertSeverityFilter(severity: AlertSeverity?) {
        _dashboardState.update { it.copy(selectedSeverityFilter = severity) }
    }

    fun acknowledgeAlert(alertId: String) {
        _dashboardState.update { state ->
            state.copy(
                alerts = state.alerts.map { alert ->
                    if (alert.id == alertId) alert.copy(acknowledged = true) else alert
                }
            )
        }
    }

    fun createIncidentFromAlert(alertId: String) {
        val alert = _dashboardState.value.alerts.find { it.id == alertId } ?: return
        val station = _dashboardState.value.stations.find { it.id == alert.stationId }
        val newIncident = SocIncident(
            id = "INC-2026-${Random.nextInt(200, 999)}",
            title = alert.title,
            stationId = alert.stationId,
            region = station?.region ?: "Global Mesh",
            severity = alert.severity,
            status = IncidentStatus.OPEN,
            startedAt = alert.timestamp,
            slaMinutesRemaining = when (alert.severity) {
                AlertSeverity.CRITICAL -> 20
                AlertSeverity.HIGH -> 45
                AlertSeverity.MEDIUM -> 90
                AlertSeverity.LOW -> 180
            },
            summary = alert.description,
            timelineNotes = listOf("Escalated from alert ${alert.id} by SOC operator.")
        )
        _dashboardState.update { state ->
            state.copy(
                incidents = listOf(newIncident) + state.incidents,
                alerts = state.alerts.map { if (it.id == alertId) it.copy(acknowledged = true) else it }
            )
        }
        _statusBannerMessage.value = "Incident ${newIncident.id} opened for ${alert.stationId}."
    }

    fun advanceIncidentStatus(incidentId: String) {
        _dashboardState.update { state ->
            state.copy(
                incidents = state.incidents.map { inc ->
                    if (inc.id != incidentId) {
                        inc
                    } else {
                        val nextStatus = when (inc.status) {
                            IncidentStatus.OPEN -> IncidentStatus.INVESTIGATING
                            IncidentStatus.INVESTIGATING -> IncidentStatus.MITIGATED
                            IncidentStatus.MITIGATED -> IncidentStatus.RESOLVED
                            IncidentStatus.RESOLVED -> IncidentStatus.OPEN
                        }
                        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                        inc.copy(
                            status = nextStatus,
                            timelineNotes = inc.timelineNotes + "Status updated to ${nextStatus.label} at $ts UTC."
                        )
                    }
                }
            )
        }
    }

    fun addIncidentNote(incidentId: String, note: String) {
        val trimmed = note.trim()
        if (trimmed.isEmpty()) return
        _dashboardState.update { state ->
            state.copy(
                incidents = state.incidents.map { inc ->
                    if (inc.id == incidentId) {
                        inc.copy(timelineNotes = inc.timelineNotes + trimmed)
                    } else {
                        inc
                    }
                }
            )
        }
    }

    fun triggerSimulatedOutage(stationId: String) {
        _dashboardState.update { current ->
            SocTelemetryGenerator.stepSimulation(current, forceOutageOnStationId = stationId)
        }
        _statusBannerMessage.value = "Simulated interruption injected on $stationId (Demo Data)."
    }

    fun stepSimulationOnce() {
        _dashboardState.update { current ->
            SocTelemetryGenerator.stepSimulation(current)
        }
    }

    fun resetSyntheticData() {
        val currentSettings = _dashboardState.value.settings
        _dashboardState.value = SocTelemetryGenerator.createInitialState(currentSettings)
        _stationAiState.value = AiResponseState.Idle
        _statusBannerMessage.value = "Synthetic telemetry baseline restored."
    }

    fun toggleLiveSimulation(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(liveSimulationEnabled = enabled) }
        }
    }

    fun updateIntervalSeconds(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(updateIntervalSeconds = seconds) }
        }
    }

    fun updateAvailabilityThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(availabilityAlertThreshold = threshold) }
        }
    }

    fun updateLatencyThreshold(thresholdMs: Float) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(latencyWarningThresholdMs = thresholdMs) }
        }
    }

    fun updateDarkMapDefault(dark: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(darkMapTilesDefault = dark) }
        }
    }

    fun requestStationAiRecommendations(stationId: String) {
        val station = _dashboardState.value.stations.find { it.id == stationId } ?: return
        stationAiJob?.cancel()
        stationAiJob = viewModelScope.launch {
            _stationAiState.value = AiResponseState.Loading
            try {
                var latestText = ""
                geminiAnalyzer.analyzeStationStream(station).collect { partial ->
                    latestText = partial
                    _stationAiState.value = AiResponseState.Streaming(partial)
                }
                _stationAiState.value = if (latestText.isNotBlank()) {
                    AiResponseState.Success(latestText)
                } else {
                    AiResponseState.Error("Gemini returned an empty diagnostic response.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Station AI analysis failed for $stationId", e)
                _stationAiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Failed to generate station AI recommendations."
                )
            }
        }
    }

    fun runAiIntelligenceQuery(prompt: String) {
        val query = prompt.trim()
        if (query.isEmpty()) return
        aiIntelJob?.cancel()
        aiIntelJob = viewModelScope.launch {
            _aiIntelState.value = AiResponseState.Loading
            try {
                var latestText = ""
                geminiAnalyzer.analyzeTelemetryPromptStream(
                    dashboardState = _dashboardState.value,
                    userQuestion = query,
                    uploadedTelemetrySnippet = _uploadedDataContent.value
                ).collect { partial ->
                    latestText = partial
                    _aiIntelState.value = AiResponseState.Streaming(partial)
                }
                if (latestText.isNotBlank()) {
                    _aiIntelState.value = AiResponseState.Success(latestText)
                    val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                    val firstSentence = latestText.lineSequence().firstOrNull { it.isNotBlank() }?.take(90)
                        ?: "AI telemetry briefing completed"
                    val feedItem = IntelligenceFeedItem(
                        id = "INTEL-AI-${Random.nextInt(100, 999)}",
                        timestamp = ts,
                        tag = "GEMINI SOC AI",
                        headline = firstSentence,
                        detail = latestText.take(200),
                        severity = com.example.model.AlertSeverity.LOW,
                        isAiGenerated = true
                    )
                    _dashboardState.update { state ->
                        state.copy(intelligenceFeed = (listOf(feedItem) + state.intelligenceFeed).take(25))
                    }
                } else {
                    _aiIntelState.value = AiResponseState.Error("Gemini returned an empty analysis.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Intelligence query failed", e)
                _aiIntelState.value = AiResponseState.Error(
                    e.localizedMessage ?: "AI analysis failed. Verify network and Firebase App Check."
                )
            }
        }
    }

    fun generateExecutiveReportBriefing() {
        reportAiJob?.cancel()
        reportAiJob = viewModelScope.launch {
            _reportAiState.value = AiResponseState.Loading
            try {
                var latestText = ""
                geminiAnalyzer.analyzeTelemetryPromptStream(
                    dashboardState = _dashboardState.value,
                    userQuestion = "Produce an executive SOC shift handoff summary covering availability KPIs, degraded nodes, critical alerts, and priority actions."
                ).collect { partial ->
                    latestText = partial
                    _reportAiState.value = AiResponseState.Streaming(partial)
                }
                _reportAiState.value = if (latestText.isNotBlank()) {
                    AiResponseState.Success(latestText)
                } else {
                    AiResponseState.Error("Gemini returned an empty briefing.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Executive report briefing failed", e)
                _reportAiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Unable to generate AI executive briefing."
                )
            }
        }
    }

    fun loadUploadedTelemetryFile(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                }
                if (text.isNullOrBlank()) {
                    _statusBannerMessage.value = "Selected file was empty."
                } else {
                    val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "uploaded_telemetry.csv"
                    _uploadedDataLabel.value = fileName
                    _uploadedDataContent.value = text.take(8000)
                    _statusBannerMessage.value = "Loaded $fileName (${text.length} chars) for Gemini analysis."
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read uploaded telemetry file", e)
                _statusBannerMessage.value = "Failed to read file: ${e.localizedMessage}"
            }
        }
    }

    fun setPastedTelemetryData(label: String, content: String) {
        if (content.isBlank()) return
        _uploadedDataLabel.value = label
        _uploadedDataContent.value = content.take(8000)
        _statusBannerMessage.value = "Loaded custom telemetry dataset ($label)."
    }

    fun clearUploadedData() {
        _uploadedDataLabel.value = null
        _uploadedDataContent.value = null
    }

    fun exportCsvReport(context: Context, type: ReportType) {
        val result = CsvExportHelper.shareCsvReport(context, type, _dashboardState.value)
        result.onSuccess { fileName ->
            _statusBannerMessage.value = "Prepared CSV report: $fileName"
        }.onFailure { err ->
            Log.e(TAG, "CSV export failed", err)
            _statusBannerMessage.value = "CSV export failed: ${err.localizedMessage}"
        }
    }

    fun dismissBanner() {
        _statusBannerMessage.value = null
    }
}
