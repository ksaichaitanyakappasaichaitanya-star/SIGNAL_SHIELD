package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CsvExportHelper
import com.example.data.ReportType
import com.example.model.AiResponseState
import com.example.model.AlertSeverity
import com.example.model.IncidentStatus
import com.example.model.SocDashboardState
import com.example.ui.components.DemoTelemetryNoticeCard
import com.example.ui.components.SocPanelCard
import com.example.ui.components.SocSectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.incidentStatusColor
import com.example.ui.components.severityColor
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocDeepNavy
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyCard
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import kotlin.math.roundToInt

@Composable
fun CommunicationAlertsScreen(
    state: SocDashboardState,
    onSelectSeverity: (AlertSeverity?) -> Unit,
    onAcknowledge: (String) -> Unit,
    onEscalateToIncident: (String) -> Unit,
    onExportAlertsCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredAlerts = remember(state.alerts, state.selectedSeverityFilter, searchQuery) {
        state.alerts.filter { alert ->
            val matchesSeverity = state.selectedSeverityFilter == null || alert.severity == state.selectedSeverityFilter
            val matchesSearch = searchQuery.isBlank() ||
                alert.stationId.contains(searchQuery, ignoreCase = true) ||
                alert.stationName.contains(searchQuery, ignoreCase = true) ||
                alert.title.contains(searchQuery, ignoreCase = true)
            matchesSeverity && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Communication Alerts",
                        subtitle = "${filteredAlerts.size} matching alerts (${state.alerts.count { !it.acknowledged }} open)",
                        icon = Icons.Default.NotificationsActive,
                        trailing = {
                            OutlinedButton(
                                onClick = onExportAlertsCsv,
                                border = BorderStroke(1.dp, SocCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SocCyan),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("export_alerts_csv_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CSV", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SocTextMuted) },
                        placeholder = { Text("Filter by station ID, name, or alert title...", color = SocTextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SocCyan,
                            unfocusedBorderColor = SocBorderSubtle,
                            focusedTextColor = SocTextPrimary,
                            unfocusedTextColor = SocTextPrimary,
                            focusedContainerColor = SocNavyElevated,
                            unfocusedContainerColor = SocNavyElevated
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedSeverityFilter == null,
                            onClick = { onSelectSeverity(null) },
                            label = { Text("All (${state.alerts.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SocCyan.copy(alpha = 0.18f),
                                selectedLabelColor = SocCyan,
                                containerColor = SocNavyElevated,
                                labelColor = SocTextSecondary
                            ),
                            modifier = Modifier.testTag("severity_filter_all")
                        )
                        AlertSeverity.entries.forEach { sev ->
                            val count = state.alerts.count { it.severity == sev }
                            FilterChip(
                                selected = state.selectedSeverityFilter == sev,
                                onClick = { onSelectSeverity(if (state.selectedSeverityFilter == sev) null else sev) },
                                label = { Text("${sev.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = severityColor(sev).copy(alpha = 0.2f),
                                    selectedLabelColor = severityColor(sev),
                                    containerColor = SocNavyElevated,
                                    labelColor = SocTextSecondary
                                ),
                                modifier = Modifier.testTag("severity_filter_${sev.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (filteredAlerts.isEmpty()) {
            item {
                SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = SocTextMuted, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No alerts match the selected severity filter.", color = SocTextSecondary)
                    }
                }
            }
        } else {
            items(filteredAlerts, key = { it.id }) { alert ->
                SocPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = severityColor(alert.severity).copy(alpha = if (alert.acknowledged) 0.2f else 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(label = alert.severity.label, color = severityColor(alert.severity))
                                Text(alert.stationId, style = MaterialTheme.typography.labelMedium, color = SocCyan)
                            }
                            Text(alert.timestamp, style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                        }
                        Text(alert.title, style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                        Text(alert.description, style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Avail at alert: ${"%.1f".format(alert.availabilityAtAlert)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!alert.acknowledged) {
                                    OutlinedButton(
                                        onClick = { onAcknowledge(alert.id) },
                                        border = BorderStroke(1.dp, SocGreen),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SocGreen),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ACK", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Button(
                                    onClick = { onEscalateToIncident(alert.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SocBlue, contentColor = SocTextPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Incident", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncidentsScreen(
    state: SocDashboardState,
    onAdvanceStatus: (String) -> Unit,
    onAddNote: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterStatus by remember { mutableStateOf<IncidentStatus?>(null) }
    val filtered = state.incidents.filter { filterStatus == null || it.status == filterStatus }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "SOC Incident Response",
                        subtitle = "${state.incidents.count { it.status != IncidentStatus.RESOLVED }} active incidents",
                        icon = Icons.Default.ReportProblem
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterStatus == null,
                            onClick = { filterStatus = null },
                            label = { Text("All (${state.incidents.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SocCyan.copy(alpha = 0.18f),
                                selectedLabelColor = SocCyan,
                                containerColor = SocNavyElevated,
                                labelColor = SocTextSecondary
                            )
                        )
                        IncidentStatus.entries.forEach { st ->
                            FilterChip(
                                selected = filterStatus == st,
                                onClick = { filterStatus = if (filterStatus == st) null else st },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = incidentStatusColor(st).copy(alpha = 0.2f),
                                    selectedLabelColor = incidentStatusColor(st),
                                    containerColor = SocNavyElevated,
                                    labelColor = SocTextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { incident ->
            var noteDraft by remember(incident.id) { mutableStateOf("") }
            SocPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = incidentStatusColor(incident.status).copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(incident.id, style = MaterialTheme.typography.labelMedium, color = SocCyan)
                            StatusPill(label = incident.severity.label, color = severityColor(incident.severity))
                        }
                        StatusPill(label = incident.status.label, color = incidentStatusColor(incident.status))
                    }

                    Text(incident.title, style = MaterialTheme.typography.titleMedium, color = SocTextPrimary)
                    Text(
                        text = "${incident.stationId} • ${incident.region} • SLA ${incident.slaMinutesRemaining}m • Started ${incident.startedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocTextMuted
                    )
                    Text(incident.summary, style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SocNavyElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("TIMELINE LOG", style = MaterialTheme.typography.labelSmall, color = SocCyan)
                        incident.timelineNotes.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = { Text("Add operator note...", style = MaterialTheme.typography.bodySmall, color = SocTextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SocCyan,
                                unfocusedBorderColor = SocBorderSubtle,
                                focusedTextColor = SocTextPrimary,
                                unfocusedTextColor = SocTextPrimary,
                                focusedContainerColor = SocNavyElevated,
                                unfocusedContainerColor = SocNavyElevated
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                onAddNote(incident.id, noteDraft)
                                noteDraft = ""
                            },
                            border = BorderStroke(1.dp, SocCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Log")
                        }
                        Button(
                            onClick = { onAdvanceStatus(incident.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = SocBlue, contentColor = SocTextPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Advance")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(
    state: SocDashboardState,
    reportAiState: AiResponseState,
    onExportReport: (ReportType) -> Unit,
    onGenerateExecutiveBriefing: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewType by remember { mutableStateOf(ReportType.STATIONS_TELEMETRY) }
    val previewContent = remember(previewType, state.tickCount, state.alerts.size, state.incidents.size) {
        CsvExportHelper.buildCsvContent(previewType, state)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { DemoTelemetryNoticeCard() }

        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "CSV Report Export Center",
                        subtitle = "Generate and share synthetic SOC CSV reports",
                        icon = Icons.Default.Summarize
                    )
                    ReportType.entries.forEach { reportType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SocNavyElevated)
                                .border(
                                    1.dp,
                                    if (previewType == reportType) SocCyan else SocBorderSubtle,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reportType.title, style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                                Text(
                                    text = "${reportType.filePrefix}_*.csv",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SocTextMuted
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { previewType = reportType },
                                    border = BorderStroke(1.dp, SocBorderSubtle),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SocTextSecondary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Preview", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { onExportReport(reportType) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SocCyan, contentColor = SocDeepNavy),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("export_csv_${reportType.name.lowercase()}")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Executive Shift Briefing
        item {
            SocPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SocCyan.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "AI Executive Shift Briefing",
                        subtitle = "Powered by Firebase AI Logic (Gemini)",
                        icon = Icons.Default.AutoAwesome
                    )
                    Button(
                        onClick = onGenerateExecutiveBriefing,
                        colors = ButtonDefaults.buttonColors(containerColor = SocBlue, contentColor = SocTextPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("generate_executive_briefing_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Gemini Shift Summary")
                    }

                    when (reportAiState) {
                        is AiResponseState.Idle -> Unit
                        is AiResponseState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SocCyan, strokeWidth = 2.dp)
                                Text("Drafting executive summary...", style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                            }
                        }
                        is AiResponseState.Streaming -> AiInsightBox("EXECUTIVE SUMMARY (STREAMING)", reportAiState.text, false)
                        is AiResponseState.Success -> AiInsightBox("EXECUTIVE SUMMARY", reportAiState.text, false)
                        is AiResponseState.Error -> AiInsightBox("SUMMARY ERROR", reportAiState.message, true)
                    }
                }
            }
        }

        // CSV Preview
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CSV PREVIEW: ${previewType.title.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SocNavyElevated)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = previewContent.lines().take(16).joinToString("\n"),
                            style = MaterialTheme.typography.labelSmall,
                            color = SocTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: SocDashboardState,
    onToggleLiveSimulation: (Boolean) -> Unit,
    onUpdateInterval: (Int) -> Unit,
    onUpdateAvailabilityThreshold: (Float) -> Unit,
    onUpdateLatencyThreshold: (Float) -> Unit,
    onUpdateDarkTilesDefault: (Boolean) -> Unit,
    onResetSyntheticData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SocSectionHeader(
                        title = "Telemetry & Alert Settings",
                        subtitle = "Configure synthetic polling & alert thresholds",
                        icon = Icons.Default.Settings
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Continuous Live Simulation", style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                            Text("Continuously update synthetic station readings", style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                        }
                        Switch(
                            checked = settings.liveSimulationEnabled,
                            onCheckedChange = onToggleLiveSimulation,
                            colors = SwitchDefaults.colors(checkedThumbColor = SocDeepNavy, checkedTrackColor = SocCyan)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Polling Interval", style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(2, 4, 8, 12).forEach { sec ->
                                FilterChip(
                                    selected = settings.updateIntervalSeconds == sec,
                                    onClick = { onUpdateInterval(sec) },
                                    label = { Text("${sec}s") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SocCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = SocCyan,
                                        containerColor = SocNavyElevated,
                                        labelColor = SocTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Alert Availability Threshold", style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                            Text("${settings.availabilityAlertThreshold.roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = SocOrange)
                        }
                        Slider(
                            value = settings.availabilityAlertThreshold,
                            onValueChange = onUpdateAvailabilityThreshold,
                            valueRange = 70f..96f,
                            colors = SliderDefaults.colors(thumbColor = SocCyan, activeTrackColor = SocCyan)
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Latency Warning Threshold", style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                            Text("${settings.latencyWarningThresholdMs.roundToInt()} ms", style = MaterialTheme.typography.labelMedium, color = SocOrange)
                        }
                        Slider(
                            value = settings.latencyWarningThresholdMs,
                            onValueChange = onUpdateLatencyThreshold,
                            valueRange = 50f..180f,
                            colors = SliderDefaults.colors(thumbColor = SocCyan, activeTrackColor = SocCyan)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Tactical OpenStreetMap Tiles", style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                            Text("Apply dark SOC navy color matrix to OSM tiles", style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                        }
                        Switch(
                            checked = settings.darkMapTilesDefault,
                            onCheckedChange = onUpdateDarkTilesDefault,
                            colors = SwitchDefaults.colors(checkedThumbColor = SocDeepNavy, checkedTrackColor = SocCyan)
                        )
                    }

                    OutlinedButton(
                        onClick = onResetSyntheticData,
                        border = BorderStroke(1.dp, SocRed.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SocRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reset_synthetic_data_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Synthetic Telemetry Baseline")
                    }
                }
            }
        }

        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("SAFETY & DATA ACCURACY DISCLOSURE", style = MaterialTheme.typography.labelSmall, color = SocCyan, fontWeight = FontWeight.Bold)
                    Text(
                        text = "• Geography: Powered by public OpenStreetMap map tiles and valid public city coordinates.\n" +
                            "• Telemetry: All station availability, signal dBm, latency, packet loss, alerts, and interruption zones are 100% synthetic DEMO DATA.\n" +
                            "• Scope: Built strictly for civilian/enterprise network monitoring demonstration — no tracking of people, hostile targets, jamming, or real military intelligence.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SocTextSecondary
                    )
                }
            }
        }
    }
}
