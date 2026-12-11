package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AiResponseState
import com.example.model.MapLayerConfig
import com.example.model.MonitoringStation
import com.example.model.SocDashboardState
import com.example.model.StationStatus
import com.example.ui.components.DemoTelemetryNoticeCard
import com.example.ui.components.MetricBadge
import com.example.ui.components.OsmMonitoringMap
import com.example.ui.components.SocPanelCard
import com.example.ui.components.SocSectionHeader
import com.example.ui.components.StationHistoryDualChart
import com.example.ui.components.StatusPill
import com.example.ui.components.stationStatusColor
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderBright
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyCard
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocRedSurface
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import kotlin.math.roundToInt

@Composable
fun GeographicMonitoringScreen(
    state: SocDashboardState,
    stationAiState: AiResponseState,
    mapFocusTrigger: Int,
    onSelectStation: (String, Boolean) -> Unit,
    onToggleLayer: ((MapLayerConfig) -> MapLayerConfig) -> Unit,
    onRequestStationAi: (String) -> Unit,
    onInjectOutage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedStation = state.selectedStation ?: state.stations.firstOrNull()
    var isMapExpanded by rememberSaveable { mutableStateOf(false) }

    if (isMapExpanded) {
        BackHandler { isMapExpanded = false }
        Box(modifier = modifier.fillMaxSize()) {
            OsmMonitoringMap(
                stations = state.stations,
                links = state.links,
                interruptionZones = state.interruptionZones,
                selectedStationId = selectedStation?.id,
                mapLayers = state.mapLayers,
                focusTrigger = mapFocusTrigger,
                onStationClick = { id ->
                    if (id.isNotBlank()) onSelectStation(id, true)
                },
                onToggleLayer = onToggleLayer,
                showLayerBar = true,
                showStationPopupOverlay = true,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = com.example.ui.theme.SocDeepNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, SocCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                TextButton(
                    onClick = { isMapExpanded = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = SocCyan),
                    modifier = Modifier.testTag("exit_full_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exit Full Map", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 900.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DemoTelemetryNoticeCard()
            }

            // Monitoring Station Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBadge(
                        label = "TOTAL STATIONS",
                        value = "${state.stations.size}",
                        valueColor = SocCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadge(
                        label = "ACTIVE",
                        value = "${state.activeStationsCount}",
                        valueColor = SocGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadge(
                        label = "INTERRUPTED",
                        value = "${state.communicationInterruptionsCount}",
                        valueColor = if (state.communicationInterruptionsCount > 0) SocRed else SocGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadge(
                        label = "AVG AVAIL",
                        value = "${"%.1f".format(state.averageAvailability)}%",
                        valueColor = if (state.averageAvailability >= 90f) SocGreen else SocOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Selectable Map Layers Bar + Full Screen Map Toggle
            item {
                SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GEOGRAPHIC MAP LAYERS",
                                style = MaterialTheme.typography.labelSmall,
                                color = SocCyan,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = { isMapExpanded = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = SocCyan),
                                modifier = Modifier.testTag("expand_full_map_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Full Screen Map", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GeoLayerToggle("Monitoring Stations", state.mapLayers.showMonitoringStations) {
                                onToggleLayer { it.copy(showMonitoringStations = !it.showMonitoringStations) }
                            }
                            GeoLayerToggle("Communication Links", state.mapLayers.showCommunicationLinks) {
                                onToggleLayer { it.copy(showCommunicationLinks = !it.showCommunicationLinks) }
                            }
                            GeoLayerToggle("Network Health", state.mapLayers.showNetworkHealth) {
                                onToggleLayer { it.copy(showNetworkHealth = !it.showNetworkHealth) }
                            }
                            GeoLayerToggle("Interruption Areas", state.mapLayers.showInterruptionAreas) {
                                onToggleLayer { it.copy(showInterruptionAreas = !it.showInterruptionAreas) }
                            }
                            GeoLayerToggle("Dark Tactical Tiles", state.mapLayers.darkTacticalTiles) {
                                onToggleLayer { it.copy(darkTacticalTiles = !it.darkTacticalTiles) }
                            }
                        }
                    }
                }
            }

            // Full-Width OpenStreetMap + Station Inspector Side-by-Side (Wide) or Stacked (Compact)
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        OsmMonitoringMap(
                            stations = state.stations,
                            links = state.links,
                            interruptionZones = state.interruptionZones,
                            selectedStationId = selectedStation?.id,
                            mapLayers = state.mapLayers,
                            focusTrigger = mapFocusTrigger,
                            onStationClick = { id ->
                                if (id.isNotBlank()) onSelectStation(id, true)
                            },
                            onToggleLayer = onToggleLayer,
                            showLayerBar = false,
                            showStationPopupOverlay = false,
                            modifier = Modifier
                                .weight(1.45f)
                                .height(540.dp)
                        )
                        if (selectedStation != null) {
                            StationInspectorCard(
                                station = selectedStation,
                                aiState = stationAiState,
                                onRequestAi = { onRequestStationAi(selectedStation.id) },
                                onInjectOutage = { onInjectOutage(selectedStation.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OsmMonitoringMap(
                            stations = state.stations,
                            links = state.links,
                            interruptionZones = state.interruptionZones,
                            selectedStationId = selectedStation?.id,
                            mapLayers = state.mapLayers,
                            focusTrigger = mapFocusTrigger,
                            onStationClick = { id ->
                                if (id.isNotBlank()) onSelectStation(id, true)
                            },
                            onToggleLayer = onToggleLayer,
                            showLayerBar = false,
                            showStationPopupOverlay = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(390.dp)
                        )

                        // Quick Station Jump Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.stations.forEach { st ->
                                val isSelected = st.id == selectedStation?.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectStation(st.id, true) },
                                    label = {
                                        Text("${st.id} (${"%.0f".format(st.availabilityPercent)}%)")
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(stationStatusColor(st.status))
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SocCyan.copy(alpha = 0.18f),
                                        selectedLabelColor = SocCyan,
                                        containerColor = SocNavyCard,
                                        labelColor = SocTextSecondary
                                    )
                                )
                            }
                        }

                        if (selectedStation != null) {
                            StationInspectorCard(
                                station = selectedStation,
                                aiState = stationAiState,
                                onRequestAi = { onRequestStationAi(selectedStation.id) },
                                onInjectOutage = { onInjectOutage(selectedStation.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StationInspectorCard(
    station: MonitoringStation,
    aiState: AiResponseState,
    onRequestAi: () -> Unit,
    onInjectOutage: () -> Unit,
    modifier: Modifier = Modifier
) {
    SocPanelCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = stationStatusColor(station.status).copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = station.id,
                            style = MaterialTheme.typography.labelMedium,
                            color = SocCyan,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(label = "DEMO DATA", color = SocBlue)
                    }
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = SocTextPrimary
                    )
                    Text(
                        text = "${station.region} • ${"%.4f".format(station.latitude)}, ${"%.4f".format(station.longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocTextMuted
                    )
                }
                StatusPill(
                    label = station.status.label,
                    color = stationStatusColor(station.status),
                    pulsing = station.status != StationStatus.OPERATIONAL
                )
            }

            // Station Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBadge(
                    label = "AVAILABILITY",
                    value = "${"%.1f".format(station.availabilityPercent)}%",
                    valueColor = stationStatusColor(station.status),
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "SIGNAL",
                    value = "${station.signalStrengthDbm.roundToInt()} dBm",
                    valueColor = SocCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBadge(
                    label = "LATENCY",
                    value = "${station.latencyMs.roundToInt()} ms",
                    valueColor = if (station.latencyMs > 95f) SocOrange else SocTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "PKT LOSS",
                    value = "${"%.2f".format(station.packetLossPercent)}%",
                    valueColor = if (station.packetLossPercent > 2f) SocRed else SocGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricBadge(
                    label = "LINKS",
                    value = "${station.activeConnections}",
                    modifier = Modifier.weight(1f)
                )
            }

            // Network Health Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Station Network Health", style = MaterialTheme.typography.bodySmall, color = SocTextSecondary)
                    Text(
                        text = "${"%.1f".format(station.bandwidthMbps)} Mbps",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocCyan
                    )
                }
                LinearProgressIndicator(
                    progress = { (station.availabilityPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = stationStatusColor(station.status),
                    trackColor = SocNavyElevated
                )
            }

            // Historical Performance Chart
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SocNavyElevated)
                    .border(1.dp, SocBorderSubtle, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "HISTORICAL PERFORMANCE (SYNTHETIC)",
                    style = MaterialTheme.typography.labelSmall,
                    color = SocTextMuted
                )
                StationHistoryDualChart(history = station.history)
            }

            // Action Buttons: Gemini AI Recommendations & Simulate Outage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRequestAi,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SocCyan,
                        contentColor = com.example.ui.theme.SocDeepNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("station_ai_recommend_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Recommendations", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onInjectOutage,
                    border = BorderStroke(1.dp, SocOrange.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SocOrange),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("inject_outage_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test Alert", style = MaterialTheme.typography.labelLarge)
                }
            }

            // AI Recommendations Result Panel
            when (aiState) {
                is AiResponseState.Idle -> Unit
                is AiResponseState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SocNavyElevated)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = SocCyan,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Gemini AI analyzing ${station.id} telemetry...",
                            style = MaterialTheme.typography.bodySmall,
                            color = SocTextSecondary
                        )
                    }
                }
                is AiResponseState.Streaming -> {
                    AiInsightBox(
                        title = "GEMINI AI RECOMMENDATIONS (STREAMING)",
                        body = aiState.text,
                        isError = false
                    )
                }
                is AiResponseState.Success -> {
                    AiInsightBox(
                        title = "GEMINI AI RECOMMENDATIONS",
                        body = aiState.text,
                        isError = false
                    )
                }
                is AiResponseState.Error -> {
                    AiInsightBox(
                        title = "AI ANALYSIS ERROR",
                        body = aiState.message,
                        isError = true
                    )
                }
            }
        }
    }
}

@Composable
fun AiInsightBox(
    title: String,
    body: String,
    isError: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (isError) SocRedSurface else SocNavyElevated,
        border = BorderStroke(1.dp, if (isError) SocRed.copy(alpha = 0.6f) else SocCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) SocRed else SocCyan,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = SocTextPrimary
            )
        }
    }
}

@Composable
private fun GeoLayerToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SocCyan.copy(alpha = 0.16f),
            selectedLabelColor = SocCyan,
            selectedLeadingIconColor = SocCyan,
            containerColor = SocNavyElevated,
            labelColor = SocTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = SocCyan,
            borderColor = SocBorderSubtle
        )
    )
}
