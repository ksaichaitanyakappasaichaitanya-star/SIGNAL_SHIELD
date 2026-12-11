package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReportType
import com.example.model.AiResponseState
import com.example.model.SocDashboardState
import com.example.ui.components.DemoTelemetryNoticeCard
import com.example.ui.components.MetricBadge
import com.example.ui.components.SocPanelCard
import com.example.ui.components.SocSectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.severityColor
import com.example.ui.components.stationStatusColor
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderBright
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocDeepNavy
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import kotlin.math.roundToInt

@Composable
fun AiIntelligenceScreen(
    state: SocDashboardState,
    aiState: AiResponseState,
    uploadedLabel: String?,
    uploadedContent: String?,
    onRunQuery: (String) -> Unit,
    onUploadFile: (Uri) -> Unit,
    onClearUploadedData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var promptText by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadFile(uri)
        }
    }

    val quickPrompts = listOf(
        "Explain degraded stations & root causes",
        "Summarize recent critical alerts",
        "Recommend link rerouting options",
        "Analyze uploaded or live telemetry"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero SOC AI Header Banner
        item {
            SocPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SocCyan.copy(alpha = 0.45f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_soc_banner_1797006724996),
                        contentDescription = "Signal Shield AI Operations Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SocDeepNavy.copy(alpha = 0.65f))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusPill(label = "GEMINI AI • FIREBASE AI LOGIC", color = SocCyan)
                        Text(
                            text = "SOC Telemetry AI Analyst",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SocTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Explain live synthetic monitoring data or upload CSV/JSON telemetry logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SocTextSecondary
                        )
                    }
                }
            }
        }

        // Upload & Query Card
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Telemetry Context",
                            style = MaterialTheme.typography.titleSmall,
                            color = SocTextPrimary
                        )
                        OutlinedButton(
                            onClick = { filePicker.launch(arrayOf("text/*", "application/json")) },
                            border = BorderStroke(1.dp, SocCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("ai_upload_file_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload CSV/JSON", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (!uploadedLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SocNavyElevated,
                            border = BorderStroke(1.dp, SocGreen.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Attached: $uploadedLabel (${uploadedContent?.length ?: 0} chars)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SocGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onClearUploadedData,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear attachment", tint = SocTextSecondary)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickPrompts.forEach { preset ->
                            AssistChip(
                                onClick = {
                                    promptText = preset
                                    onRunQuery(preset)
                                },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = SocNavyElevated,
                                    labelColor = SocCyan
                                ),
                                border = BorderStroke(1.dp, SocBorderBright)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        placeholder = {
                            Text(
                                "Ask Gemini to analyze station anomalies, latency spikes, or uploaded logs...",
                                style = MaterialTheme.typography.bodySmall,
                                color = SocTextMuted
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SocCyan,
                            unfocusedBorderColor = SocBorderSubtle,
                            focusedTextColor = SocTextPrimary,
                            unfocusedTextColor = SocTextPrimary,
                            focusedContainerColor = SocNavyElevated,
                            unfocusedContainerColor = SocNavyElevated
                        ),
                        shape = RoundedCornerShape(10.dp),
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input")
                    )

                    Button(
                        onClick = { onRunQuery(promptText.ifBlank { quickPrompts.first() }) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SocCyan,
                            contentColor = SocDeepNavy
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_run_analysis_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run Gemini Analysis", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Streaming / Success / Error AI Output
        item {
            when (aiState) {
                is AiResponseState.Idle -> {
                    SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SocCyan)
                            Text(
                                text = "Select a quick prompt above or enter a custom question to stream live Gemini AI SOC analysis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SocTextSecondary
                            )
                        }
                    }
                }
                is AiResponseState.Loading -> {
                    SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = SocCyan,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Streaming telemetry diagnostics from Gemini...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SocTextPrimary
                            )
                        }
                    }
                }
                is AiResponseState.Streaming -> {
                    AiInsightBox(title = "GEMINI SOC ANALYSIS (LIVE STREAM)", body = aiState.text, isError = false)
                }
                is AiResponseState.Success -> {
                    AiInsightBox(title = "GEMINI SOC ANALYSIS", body = aiState.text, isError = false)
                }
                is AiResponseState.Error -> {
                    AiInsightBox(title = "GEMINI ANALYSIS ERROR", body = aiState.message, isError = true)
                }
            }
        }

        // Intelligence Feed History
        item {
            SocSectionHeader(
                title = "Intelligence Feed Log",
                subtitle = "${state.intelligenceFeed.size} telemetry briefings",
                icon = Icons.Default.AutoAwesome
            )
        }

        items(state.intelligenceFeed, key = { it.id }) { feed ->
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = feed.tag,
                            color = if (feed.isAiGenerated) SocCyan else severityColor(feed.severity)
                        )
                        Text(feed.timestamp, style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                    }
                    Text(feed.headline, style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                    Text(feed.detail, style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                }
            }
        }
    }
}

@Composable
fun DataAnalysisScreen(
    state: SocDashboardState,
    uploadedLabel: String?,
    uploadedContent: String?,
    onUploadFile: (Uri) -> Unit,
    onPasteSampleData: (String, String) -> Unit,
    onSendToAi: () -> Unit,
    onExportCsv: (ReportType) -> Unit,
    modifier: Modifier = Modifier
) {
    var pasteInput by remember { mutableStateOf("") }
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onUploadFile(uri)
    }

    val bestStation = state.stations.maxByOrNull { it.availabilityPercent }
    val worstStation = state.stations.minByOrNull { it.availabilityPercent }
    val meanLatency = if (state.stations.isEmpty()) 0f else state.stations.map { it.latencyMs }.average().toFloat()
    val meanPacketLoss = if (state.stations.isEmpty()) 0f else state.stations.map { it.packetLossPercent }.average().toFloat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { DemoTelemetryNoticeCard() }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBadge(
                    label = "PEAK NODE",
                    value = bestStation?.id ?: "-",
                    valueColor = SocGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "LOWEST NODE",
                    value = worstStation?.id ?: "-",
                    valueColor = SocRed,
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "MEAN LATENCY",
                    value = "${meanLatency.roundToInt()} ms",
                    valueColor = SocCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "MEAN LOSS",
                    value = "${"%.2f".format(meanPacketLoss)}%",
                    valueColor = SocOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Upload / Paste Custom Dataset Card
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Telemetry Dataset Explorer",
                        subtitle = uploadedLabel ?: "Inspecting live synthetic 10-station matrix",
                        icon = Icons.Default.Dataset
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { filePicker.launch(arrayOf("text/*", "application/json")) },
                            border = BorderStroke(1.dp, SocCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("data_upload_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import CSV")
                        }
                        Button(
                            onClick = { onExportCsv(ReportType.STATIONS_TELEMETRY) },
                            colors = ButtonDefaults.buttonColors(containerColor = SocBlue, contentColor = SocTextPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("data_export_csv_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                    }

                    OutlinedTextField(
                        value = pasteInput,
                        onValueChange = { pasteInput = it },
                        placeholder = {
                            Text("Optional: paste raw CSV/JSON telemetry rows here...", style = MaterialTheme.typography.bodySmall, color = SocTextMuted)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SocCyan,
                            unfocusedBorderColor = SocBorderSubtle,
                            focusedTextColor = SocTextPrimary,
                            unfocusedTextColor = SocTextPrimary,
                            focusedContainerColor = SocNavyElevated,
                            unfocusedContainerColor = SocNavyElevated
                        ),
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pasteInput.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onPasteSampleData("pasted_telemetry.csv", pasteInput)
                                    pasteInput = ""
                                },
                                border = BorderStroke(1.dp, SocGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SocGreen),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Load Pasted Data")
                            }
                        }
                        Button(
                            onClick = onSendToAi,
                            colors = ButtonDefaults.buttonColors(containerColor = SocCyan, contentColor = SocDeepNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Explain Dataset with Gemini")
                        }
                    }

                    if (!uploadedContent.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SocNavyElevated)
                                .border(1.dp, SocBorderSubtle, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = uploadedContent.take(600),
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Station Telemetry Matrix Table
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SYNTHETIC STATION TELEMETRY MATRIX",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocCyan,
                        fontWeight = FontWeight.Bold
                    )
                    state.stations.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SocNavyElevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(st.id, style = MaterialTheme.typography.labelMedium, color = SocCyan)
                                Text(st.name, style = MaterialTheme.typography.bodySmall, color = SocTextPrimary)
                            }
                            Text(
                                text = "${"%.1f".format(st.availabilityPercent)}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = stationStatusColor(st.status),
                                modifier = Modifier.weight(0.55f)
                            )
                            Text(
                                text = "${st.signalStrengthDbm.roundToInt()}dBm",
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextSecondary,
                                modifier = Modifier.weight(0.6f)
                            )
                            Text(
                                text = "${st.latencyMs.roundToInt()}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextSecondary,
                                modifier = Modifier.weight(0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
