package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MapLayerConfig
import com.example.model.NavSection
import com.example.model.SocDashboardState
import com.example.ui.components.AlertDistributionDonutChart
import com.example.ui.components.CommunicationAvailabilityBarChart
import com.example.ui.components.DemoTelemetryNoticeCard
import com.example.ui.components.KpiSparklineCard
import com.example.ui.components.OsmMonitoringMap
import com.example.ui.components.SignalStrengthLineChart
import com.example.ui.components.SocPanelCard
import com.example.ui.components.SocSectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.incidentStatusColor
import com.example.ui.components.severityColor
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import kotlin.math.roundToInt

@Composable
fun OverviewScreen(
    state: SocDashboardState,
    mapFocusTrigger: Int,
    onStationSelected: (String) -> Unit,
    onInspectStation: (String) -> Unit,
    onToggleMapLayer: ((MapLayerConfig) -> MapLayerConfig) -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onNavigate: (NavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 880.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DemoTelemetryNoticeCard()
            }

            // Top 5 KPI Cards
            item {
                KpiOverviewGrid(
                    state = state,
                    isWide = isWide,
                    onNavigate = onNavigate
                )
            }

            // Main Dashboard: Interactive OpenStreetMap + Right-side Analytics Panels
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.45f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OverviewMapCard(
                                state = state,
                                mapFocusTrigger = mapFocusTrigger,
                                onStationSelected = onStationSelected,
                                onInspectStation = onInspectStation,
                                onToggleMapLayer = onToggleMapLayer,
                                onExpandMap = { onNavigate(NavSection.GEOGRAPHIC_MONITORING) }
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SignalAndAvailabilityPanels(state = state)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OverviewMapCard(
                            state = state,
                            mapFocusTrigger = mapFocusTrigger,
                            onStationSelected = onStationSelected,
                            onInspectStation = onInspectStation,
                            onToggleMapLayer = onToggleMapLayer,
                            onExpandMap = { onNavigate(NavSection.GEOGRAPHIC_MONITORING) }
                        )
                        SignalAndAvailabilityPanels(state = state)
                    }
                }
            }

            // Alert Distribution Donut + System Health Panel
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AlertDistributionCard(
                            state = state,
                            modifier = Modifier.weight(1f),
                            onViewAll = { onNavigate(NavSection.COMMUNICATION_ALERTS) }
                        )
                        SystemHealthPanelCard(
                            state = state,
                            modifier = Modifier.weight(1f),
                            onViewAll = { onNavigate(NavSection.NETWORK_HEALTH) }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AlertDistributionCard(
                            state = state,
                            onViewAll = { onNavigate(NavSection.COMMUNICATION_ALERTS) }
                        )
                        SystemHealthPanelCard(
                            state = state,
                            onViewAll = { onNavigate(NavSection.NETWORK_HEALTH) }
                        )
                    }
                }
            }

            // Recent Alerts Table + Recent Incidents Panel
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RecentAlertsCard(
                            state = state,
                            onAcknowledge = onAcknowledgeAlert,
                            onViewAll = { onNavigate(NavSection.COMMUNICATION_ALERTS) },
                            modifier = Modifier.weight(1.25f)
                        )
                        RecentIncidentsCard(
                            state = state,
                            onViewAll = { onNavigate(NavSection.INCIDENTS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        RecentAlertsCard(
                            state = state,
                            onAcknowledge = onAcknowledgeAlert,
                            onViewAll = { onNavigate(NavSection.COMMUNICATION_ALERTS) }
                        )
                        RecentIncidentsCard(
                            state = state,
                            onViewAll = { onNavigate(NavSection.INCIDENTS) }
                        )
                    }
                }
            }

            // Bottom AI Intelligence Feed
            item {
                IntelligenceFeedCard(
                    state = state,
                    onOpenAiCenter = { onNavigate(NavSection.AI_INTELLIGENCE) }
                )
            }
        }
    }
}

@Composable
private fun KpiOverviewGrid(
    state: SocDashboardState,
    isWide: Boolean,
    onNavigate: (NavSection) -> Unit
) {
    val activeSpark = state.stations.map { it.availabilityPercent }
    val signalSpark = state.globalSignalHistory.ifEmpty { listOf(-68f, -66f) }
    val availSpark = state.globalAvailabilityHistory.ifEmpty { listOf(93f, 94f) }
    val connSpark = state.globalConnectionHistory.map { it.toFloat() }.ifEmpty { listOf(12000f, 12500f) }
    val interruptionSpark = state.stations.map { it.packetLossPercent }

    val cards = listOf(
        @Composable { mod: Modifier ->
            KpiSparklineCard(
                title = "Active Stations",
                value = "${state.activeStationsCount}/${state.stations.size}",
                deltaLabel = "${state.stations.size} Global Nodes",
                accentColor = SocCyan,
                icon = Icons.Default.CellTower,
                sparklinePoints = activeSpark,
                modifier = mod.testTag("kpi_active_stations"),
                onClick = { onNavigate(NavSection.LIVE_MONITORING) }
            )
        },
        @Composable { mod: Modifier ->
            KpiSparklineCard(
                title = "Signal Availability",
                value = "${"%.1f".format(state.averageAvailability)}%",
                deltaLabel = "Avg Mesh Uptime",
                accentColor = if (state.averageAvailability >= 90f) SocGreen else SocOrange,
                icon = Icons.Default.SignalCellularAlt,
                sparklinePoints = availSpark,
                modifier = mod.testTag("kpi_signal_availability"),
                onClick = { onNavigate(NavSection.SIGNAL_ANALYTICS) }
            )
        },
        @Composable { mod: Modifier ->
            KpiSparklineCard(
                title = "Interruptions",
                value = "${state.communicationInterruptionsCount}",
                deltaLabel = "${state.interruptedStationsCount} Critical Zones",
                accentColor = if (state.interruptedStationsCount > 0) SocRed else SocOrange,
                icon = Icons.Default.Warning,
                sparklinePoints = interruptionSpark,
                modifier = mod.testTag("kpi_interruptions"),
                onClick = { onNavigate(NavSection.COMMUNICATION_ALERTS) }
            )
        },
        @Composable { mod: Modifier ->
            KpiSparklineCard(
                title = "Active Connections",
                value = "${state.totalActiveConnections}",
                deltaLabel = "Simulated Links",
                accentColor = SocBlue,
                icon = Icons.Default.Hub,
                sparklinePoints = connSpark,
                modifier = mod.testTag("kpi_connections"),
                onClick = { onNavigate(NavSection.GEOGRAPHIC_MONITORING) }
            )
        },
        @Composable { mod: Modifier ->
            KpiSparklineCard(
                title = "System Health",
                value = "${"%.0f".format(state.systemHealthScore)}%",
                deltaLabel = "5 Subsystems Online",
                accentColor = SocGreen,
                icon = Icons.Default.HealthAndSafety,
                sparklinePoints = signalSpark,
                modifier = mod.testTag("kpi_system_health"),
                onClick = { onNavigate(NavSection.NETWORK_HEALTH) }
            )
        }
    )

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            cards.forEach { card -> card(Modifier.weight(1f)) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards[0](Modifier.weight(1f))
                cards[1](Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards[2](Modifier.weight(1f))
                cards[3](Modifier.weight(1f))
            }
            cards[4](Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OverviewMapCard(
    state: SocDashboardState,
    mapFocusTrigger: Int,
    onStationSelected: (String) -> Unit,
    onInspectStation: (String) -> Unit,
    onToggleMapLayer: ((MapLayerConfig) -> MapLayerConfig) -> Unit,
    onExpandMap: () -> Unit
) {
    SocPanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "Global Signal Coverage Map",
                subtitle = "Interactive OpenStreetMap • Tap any station marker",
                icon = Icons.Default.Map,
                trailing = {
                    TextButton(
                        onClick = onExpandMap,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("Full Map", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            OsmMonitoringMap(
                stations = state.stations,
                links = state.links,
                interruptionZones = state.interruptionZones,
                selectedStationId = state.selectedStationId,
                mapLayers = state.mapLayers,
                focusTrigger = mapFocusTrigger,
                onStationClick = { id -> if (id.isBlank()) onStationSelected("") else onStationSelected(id) },
                onToggleLayer = onToggleMapLayer,
                onInspectStationDetails = onInspectStation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            )
        }
    }
}

@Composable
private fun SignalAndAvailabilityPanels(state: SocDashboardState) {
    SocPanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "Signal Strength Telemetry",
                subtitle = "Mean carrier floor across stations • ${state.lastTickTimestamp}",
                icon = Icons.Default.Analytics
            )
            SignalStrengthLineChart(
                values = state.globalSignalHistory,
                timestamps = state.globalTimestamps
            )
        }
    }

    SocPanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "Communication Availability",
                subtitle = "Live mesh uptime vs threshold • Tick #${state.tickCount}",
                icon = Icons.Default.SignalCellularAlt
            )
            CommunicationAvailabilityBarChart(
                values = state.globalAvailabilityHistory,
                threshold = state.settings.availabilityAlertThreshold,
                timestamps = state.globalTimestamps
            )
        }
    }
}

@Composable
private fun AlertDistributionCard(
    state: SocDashboardState,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    SocPanelCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SocSectionHeader(
                title = "Alert Severity Distribution",
                subtitle = "Synthetic alert breakdown",
                icon = Icons.Default.NotificationsActive,
                trailing = {
                    TextButton(
                        onClick = onViewAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("Alerts", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            AlertDistributionDonutChart(alerts = state.alerts)
        }
    }
}

@Composable
private fun SystemHealthPanelCard(
    state: SocDashboardState,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    SocPanelCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "System Health Matrix",
                subtitle = "Core SOC pipeline subsystems",
                icon = Icons.Default.Security,
                trailing = {
                    TextButton(
                        onClick = onViewAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("Details", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            state.subsystems.forEach { sub ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sub.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = SocTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${sub.loadPercent.roundToInt()}% • ${sub.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sub.healthy) SocGreen else SocOrange
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (sub.loadPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (sub.loadPercent > 70f) SocOrange else SocCyan,
                        trackColor = SocNavyElevated
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentAlertsCard(
    state: SocDashboardState,
    onAcknowledge: (String) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    SocPanelCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "Recent Communication Alerts",
                subtitle = "${state.alerts.count { !it.acknowledged }} unacknowledged",
                icon = Icons.Default.NotificationsActive,
                trailing = {
                    TextButton(
                        onClick = onViewAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("View All", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            state.alerts.take(4).forEachIndexed { idx, alert ->
                if (idx > 0) HorizontalDivider(color = SocBorderSubtle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                label = alert.severity.label,
                                color = severityColor(alert.severity)
                            )
                            Text(
                                text = alert.stationId,
                                style = MaterialTheme.typography.labelMedium,
                                color = SocCyan
                            )
                            Text(
                                text = alert.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SocTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!alert.acknowledged) {
                        TextButton(
                            onClick = { onAcknowledge(alert.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = SocGreen)
                        ) {
                            Text("ACK", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        Text(
                            text = "ACKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = SocTextMuted,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentIncidentsCard(
    state: SocDashboardState,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    SocPanelCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "Recent Incidents",
                subtitle = "Active SLA response queue",
                icon = Icons.Default.ReportProblem,
                trailing = {
                    TextButton(
                        onClick = onViewAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("Manage", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            state.incidents.take(3).forEach { inc ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SocNavyElevated)
                        .border(1.dp, SocBorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onViewAll() }
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = inc.id,
                                style = MaterialTheme.typography.labelMedium,
                                color = SocCyan,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                label = inc.status.label,
                                color = incidentStatusColor(inc.status)
                            )
                        }
                        Text(
                            text = inc.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = SocTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${inc.stationId} • SLA ${inc.slaMinutesRemaining}m • Started ${inc.startedAt}",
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
private fun IntelligenceFeedCard(
    state: SocDashboardState,
    onOpenAiCenter: () -> Unit
) {
    SocPanelCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = SocCyan.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SocSectionHeader(
                title = "AI & Telemetry Intelligence Feed",
                subtitle = "Automated observations & Gemini SOC analyst briefings",
                icon = Icons.Default.AutoAwesome,
                trailing = {
                    TextButton(
                        onClick = onOpenAiCenter,
                        colors = ButtonDefaults.textButtonColors(contentColor = SocCyan)
                    ) {
                        Text("Ask Gemini AI", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
            state.intelligenceFeed.take(4).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SocNavyElevated)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (item.isAiGenerated) SocCyan else severityColor(item.severity))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isAiGenerated) SocCyan else severityColor(item.severity),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = SocTextMuted
                            )
                        }
                        Text(
                            text = item.headline,
                            style = MaterialTheme.typography.titleSmall,
                            color = SocTextPrimary
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = SocTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
