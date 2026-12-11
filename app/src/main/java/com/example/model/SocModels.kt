package com.example.model

enum class NavSection(val route: String, val label: String, val shortLabel: String) {
    OVERVIEW("overview", "Overview", "Overview"),
    GEOGRAPHIC_MONITORING("geographic_monitoring", "Geographic Monitoring", "Geo Map"),
    LIVE_MONITORING("live_monitoring", "Live Monitoring", "Live"),
    SIGNAL_ANALYTICS("signal_analytics", "Signal Analytics", "Analytics"),
    NETWORK_HEALTH("network_health", "Network Health", "Health"),
    AI_INTELLIGENCE("ai_intelligence", "AI Intelligence", "AI Intel"),
    COMMUNICATION_ALERTS("communication_alerts", "Communication Alerts", "Alerts"),
    INCIDENTS("incidents", "Incidents", "Incidents"),
    DATA_ANALYSIS("data_analysis", "Data Analysis", "Data"),
    REPORTS("reports", "Reports", "Reports"),
    SETTINGS("settings", "Settings", "Settings")
}

enum class StationStatus(val label: String) {
    OPERATIONAL("Operational"),
    DEGRADED("Degraded"),
    INTERRUPTED("Interrupted")
}

enum class AlertSeverity(val label: String) {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class IncidentStatus(val label: String) {
    OPEN("Open"),
    INVESTIGATING("Investigating"),
    MITIGATED("Mitigated"),
    RESOLVED("Resolved")
}

data class StationMetricPoint(
    val timestampLabel: String,
    val signalStrengthDbm: Float,
    val availabilityPercent: Float,
    val latencyMs: Float,
    val packetLossPercent: Float
)

data class MonitoringStation(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val status: StationStatus,
    val availabilityPercent: Float,
    val signalStrengthDbm: Float,
    val latencyMs: Float,
    val packetLossPercent: Float,
    val activeConnections: Int,
    val bandwidthMbps: Float,
    val uptimeHours: Int,
    val linkPeerIds: List<String>,
    val history: List<StationMetricPoint>
)

data class CommunicationLink(
    val id: String,
    val sourceId: String,
    val targetId: String,
    val throughputGbps: Float,
    val latencyMs: Float,
    val healthy: Boolean
)

data class InterruptionZone(
    val id: String,
    val label: String,
    val centerLat: Double,
    val centerLon: Double,
    val radiusKm: Double,
    val severity: AlertSeverity,
    val affectedStationIds: List<String>,
    val causeSummary: String
)

data class CommunicationAlert(
    val id: String,
    val stationId: String,
    val stationName: String,
    val severity: AlertSeverity,
    val title: String,
    val description: String,
    val timestamp: String,
    val availabilityAtAlert: Float,
    val acknowledged: Boolean = false
)

data class SocIncident(
    val id: String,
    val title: String,
    val stationId: String,
    val region: String,
    val severity: AlertSeverity,
    val status: IncidentStatus,
    val startedAt: String,
    val slaMinutesRemaining: Int,
    val summary: String,
    val timelineNotes: List<String>
)

data class IntelligenceFeedItem(
    val id: String,
    val timestamp: String,
    val tag: String,
    val headline: String,
    val detail: String,
    val severity: AlertSeverity,
    val isAiGenerated: Boolean = false
)

data class SystemSubsystemHealth(
    val name: String,
    val statusLabel: String,
    val loadPercent: Float,
    val latencyMs: Int,
    val healthy: Boolean
)

data class MapLayerConfig(
    val showMonitoringStations: Boolean = true,
    val showCommunicationLinks: Boolean = true,
    val showNetworkHealth: Boolean = true,
    val showInterruptionAreas: Boolean = true,
    val darkTacticalTiles: Boolean = true
)

data class SocSettings(
    val liveSimulationEnabled: Boolean = true,
    val updateIntervalSeconds: Int = 2,
    val availabilityAlertThreshold: Float = 88f,
    val latencyWarningThresholdMs: Float = 95f,
    val darkMapTilesDefault: Boolean = true
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class SocDashboardState(
    val stations: List<MonitoringStation> = emptyList(),
    val links: List<CommunicationLink> = emptyList(),
    val interruptionZones: List<InterruptionZone> = emptyList(),
    val alerts: List<CommunicationAlert> = emptyList(),
    val incidents: List<SocIncident> = emptyList(),
    val intelligenceFeed: List<IntelligenceFeedItem> = emptyList(),
    val subsystems: List<SystemSubsystemHealth> = emptyList(),
    val globalSignalHistory: List<Float> = emptyList(),
    val globalAvailabilityHistory: List<Float> = emptyList(),
    val globalConnectionHistory: List<Int> = emptyList(),
    val globalTimestamps: List<String> = emptyList(),
    val selectedStationId: String? = null,
    val selectedSeverityFilter: AlertSeverity? = null,
    val mapLayers: MapLayerConfig = MapLayerConfig(),
    val settings: SocSettings = SocSettings(),
    val liveDateLabel: String = "",
    val liveClockLocal: String = "",
    val liveClockUtc: String = "",
    val nextTickInSeconds: Int = 2,
    val lastTickTimestamp: String = "",
    val tickCount: Int = 0
) {
    val activeStationsCount: Int
        get() = stations.count { it.status == StationStatus.OPERATIONAL }

    val interruptedStationsCount: Int
        get() = stations.count { it.status == StationStatus.INTERRUPTED }

    val degradedStationsCount: Int
        get() = stations.count { it.status == StationStatus.DEGRADED }

    val averageAvailability: Float
        get() = if (stations.isEmpty()) 0f else stations.map { it.availabilityPercent }.average().toFloat()

    val totalActiveConnections: Int
        get() = stations.sumOf { it.activeConnections }

    val communicationInterruptionsCount: Int
        get() = stations.count { it.status != StationStatus.OPERATIONAL }

    val systemHealthScore: Float
        get() {
            if (stations.isEmpty()) return 100f
            val avgAvail = averageAvailability
            val healthyRatio = subsystems.count { it.healthy }.toFloat() / subsystems.size.coerceAtLeast(1)
            return ((avgAvail * 0.7f) + (healthyRatio * 100f * 0.3f)).coerceIn(0f, 100f)
        }

    val selectedStation: MonitoringStation?
        get() = stations.find { it.id == selectedStationId }
}
