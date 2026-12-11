package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.SocDashboardState
import com.example.model.StationStatus
import com.example.ui.components.CommunicationAvailabilityBarChart
import com.example.ui.components.DemoTelemetryNoticeCard
import com.example.ui.components.MetricBadge
import com.example.ui.components.MiniSparkline
import com.example.ui.components.SignalStrengthLineChart
import com.example.ui.components.SocPanelCard
import com.example.ui.components.SocSectionHeader
import com.example.ui.components.StationHistoryDualChart
import com.example.ui.components.StatusPill
import com.example.ui.components.stationStatusColor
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
fun LiveMonitoringScreen(
    state: SocDashboardState,
    onToggleSimulation: (Boolean) -> Unit,
    onStepOnce: () -> Unit,
    onInjectOutage: (String) -> Unit,
    onInspectOnMap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DemoTelemetryNoticeCard() }

        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Live Synthetic Telemetry Stream",
                        subtitle = "${state.liveDateLabel} ${state.liveClockLocal} • Tick #${state.tickCount} (${state.lastTickTimestamp})",
                        icon = Icons.Default.CellTower,
                        trailing = {
                            StatusPill(
                                label = if (state.settings.liveSimulationEnabled) "LIVE ${state.nextTickInSeconds}s" else "PAUSED",
                                color = if (state.settings.liveSimulationEnabled) SocGreen else SocOrange,
                                pulsing = state.settings.liveSimulationEnabled
                            )
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onToggleSimulation(!state.settings.liveSimulationEnabled) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.settings.liveSimulationEnabled) SocOrange else SocGreen,
                                contentColor = SocDeepNavy
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("toggle_simulation_button")
                        ) {
                            Icon(
                                imageVector = if (state.settings.liveSimulationEnabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.settings.liveSimulationEnabled) "Pause Stream" else "Resume Stream")
                        }
                        OutlinedButton(
                            onClick = onStepOnce,
                            border = BorderStroke(1.dp, SocCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocCyan),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Step")
                        }
                    }
                }
            }
        }

        items(state.stations, key = { it.id }) { station ->
            SocPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = stationStatusColor(station.status).copy(alpha = 0.4f),
                onClick = { onInspectOnMap(station.id) }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Text(
                                    text = station.region,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SocTextMuted
                                )
                            }
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = SocTextPrimary
                            )
                        }
                        StatusPill(
                            label = station.status.label,
                            color = stationStatusColor(station.status),
                            pulsing = station.status != StationStatus.OPERATIONAL
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetricBadge(
                            label = "AVAIL",
                            value = "${"%.1f".format(station.availabilityPercent)}%",
                            valueColor = stationStatusColor(station.status),
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "SIGNAL",
                            value = "${station.signalStrengthDbm.roundToInt()}dBm",
                            valueColor = SocCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "LAT",
                            value = "${station.latencyMs.roundToInt()}ms",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "LOSS",
                            value = "${"%.2f".format(station.packetLossPercent)}%",
                            valueColor = if (station.packetLossPercent > 2f) SocRed else SocGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniSparkline(
                            values = station.history.map { it.availabilityPercent },
                            lineColor = stationStatusColor(station.status),
                            modifier = Modifier.width(120.dp).height(26.dp)
                        )
                        OutlinedButton(
                            onClick = { onInjectOutage(station.id) },
                            border = BorderStroke(1.dp, SocOrange.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simulate Dip", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignalAnalyticsScreen(
    state: SocDashboardState,
    modifier: Modifier = Modifier
) {
    var selectedId by remember { mutableStateOf(state.selectedStationId ?: state.stations.firstOrNull()?.id) }
    val station = state.stations.find { it.id == selectedId } ?: state.stations.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Global Signal Strength Trend",
                        subtitle = "Synthetic RF carrier floor across 10 hubs",
                        icon = Icons.Default.Analytics
                    )
                    SignalStrengthLineChart(
                        values = state.globalSignalHistory,
                        timestamps = state.globalTimestamps
                    )
                }
            }
        }

        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Communication Availability Window",
                        subtitle = "Threshold set at ${state.settings.availabilityAlertThreshold.roundToInt()}%",
                        icon = Icons.Default.CellTower
                    )
                    CommunicationAvailabilityBarChart(
                        values = state.globalAvailabilityHistory,
                        threshold = state.settings.availabilityAlertThreshold,
                        timestamps = state.globalTimestamps
                    )
                }
            }
        }

        if (station != null) {
            item {
                SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SocSectionHeader(
                            title = "Station-Level Signal Drilldown",
                            subtitle = "Select a monitoring node to inspect",
                            icon = Icons.Default.Hub
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.stations.forEach { st ->
                                FilterChip(
                                    selected = st.id == station.id,
                                    onClick = { selectedId = st.id },
                                    label = { Text(st.id) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SocCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = SocCyan,
                                        containerColor = SocNavyElevated,
                                        labelColor = SocTextSecondary
                                    )
                                )
                            }
                        }
                        Text(
                            text = "${station.name} (${station.region})",
                            style = MaterialTheme.typography.titleMedium,
                            color = SocTextPrimary
                        )
                        SignalStrengthLineChart(
                            values = station.history.map { it.signalStrengthDbm },
                            titleLabel = "${station.id} Signal Strength (dBm)",
                            lineColor = SocBlue,
                            timestamps = station.history.map { it.timestampLabel }
                        )
                        StationHistoryDualChart(history = station.history)
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkHealthScreen(
    state: SocDashboardState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SocPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SocGreen.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Composite System Health",
                        subtitle = "Telemetry & platform subsystems",
                        icon = Icons.Default.HealthAndSafety,
                        trailing = {
                            Text(
                                text = "${"%.1f".format(state.systemHealthScore)}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (state.systemHealthScore >= 85f) SocGreen else SocOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    state.subsystems.forEach { sub ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SocNavyElevated)
                                .border(1.dp, SocBorderSubtle, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(sub.name, style = MaterialTheme.typography.titleSmall, color = SocTextPrimary)
                                StatusPill(
                                    label = sub.statusLabel,
                                    color = if (sub.healthy) SocGreen else SocOrange
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (sub.loadPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (sub.loadPercent > 70f) SocOrange else SocCyan,
                                trackColor = SocNavyCard
                            )
                            Text(
                                text = "CPU/Queue Load: ${sub.loadPercent.roundToInt()}% • Avg Response: ${sub.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextMuted
                            )
                        }
                    }
                }
            }
        }

        item {
            SocPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocSectionHeader(
                        title = "Active Communication Mesh Links",
                        subtitle = "${state.links.count { it.healthy }}/${state.links.size} links nominal",
                        icon = Icons.Default.Hub
                    )
                    state.links.forEach { link ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SocNavyElevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${link.sourceId} ↔ ${link.targetId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SocTextPrimary
                                )
                                Text(
                                    text = "${"%.1f".format(link.throughputGbps)} Gbps • ${link.latencyMs.roundToInt()}ms RTT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SocTextSecondary
                                )
                            }
                            StatusPill(
                                label = if (link.healthy) "NOMINAL" else "DEGRADED",
                                color = if (link.healthy) SocGreen else SocOrange
                            )
                        }
                    }
                }
            }
        }
    }
}
