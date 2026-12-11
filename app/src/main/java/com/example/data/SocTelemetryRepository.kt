package com.example.data

import com.example.model.AlertSeverity
import com.example.model.CommunicationAlert
import com.example.model.CommunicationLink
import com.example.model.IncidentStatus
import com.example.model.IntelligenceFeedItem
import com.example.model.InterruptionZone
import com.example.model.MonitoringStation
import com.example.model.SocDashboardState
import com.example.model.SocIncident
import com.example.model.SocSettings
import com.example.model.StationMetricPoint
import com.example.model.StationStatus
import com.example.model.SystemSubsystemHealth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt
import kotlin.random.Random

object SocTelemetryGenerator {

    private fun formatUtcTime(ms: Long): String {
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(ms))
    }

    private fun formatLocalTime(ms: Long): String {
        val fmt = SimpleDateFormat("HH:mm:ss z", Locale.getDefault())
        return fmt.format(Date(ms))
    }

    private fun formatLocalDate(ms: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(ms))
    }

    fun withLiveClock(
        state: SocDashboardState,
        nowMs: Long = System.currentTimeMillis(),
        nextTickInSeconds: Int = state.nextTickInSeconds
    ): SocDashboardState {
        return state.copy(
            liveDateLabel = formatLocalDate(nowMs),
            liveClockLocal = formatLocalTime(nowMs),
            liveClockUtc = "${formatUtcTime(nowMs)} UTC",
            nextTickInSeconds = nextTickInSeconds
        )
    }

    fun createInitialState(settings: SocSettings = SocSettings()): SocDashboardState {
        val now = System.currentTimeMillis()
        val stations = listOf(
            buildSeedStation(
                id = "STN-NYC-01",
                name = "New York Metro Hub",
                region = "North America East",
                lat = 40.7128,
                lon = -74.0060,
                baseAvail = 98.4f,
                baseSignal = -62f,
                baseLatency = 24f,
                baseLoss = 0.12f,
                connections = 1840,
                bandwidth = 940f,
                uptimeHours = 1420,
                peers = listOf("STN-TOR-10", "STN-LON-02"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-LON-02",
                name = "London Docklands Relay",
                region = "Europe West",
                lat = 51.5074,
                lon = -0.1278,
                baseAvail = 96.8f,
                baseSignal = -65f,
                baseLatency = 31f,
                baseLoss = 0.28f,
                connections = 1620,
                bandwidth = 880f,
                uptimeHours = 980,
                peers = listOf("STN-NYC-01", "STN-FRA-03"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-FRA-03",
                name = "Frankfurt Exchange Node",
                region = "Europe Central",
                lat = 50.1109,
                lon = 8.6821,
                baseAvail = 84.5f,
                baseSignal = -78f,
                baseLatency = 88f,
                baseLoss = 1.85f,
                connections = 1190,
                bandwidth = 610f,
                uptimeHours = 640,
                peers = listOf("STN-LON-02", "STN-DXB-09"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-TOK-04",
                name = "Tokyo Bay Telemetry",
                region = "Asia Pacific East",
                lat = 35.6762,
                lon = 139.6503,
                baseAvail = 99.1f,
                baseSignal = -59f,
                baseLatency = 19f,
                baseLoss = 0.08f,
                connections = 2150,
                bandwidth = 1120f,
                uptimeHours = 2190,
                peers = listOf("STN-SIN-05", "STN-SFO-07"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-SIN-05",
                name = "Singapore Harbour Hub",
                region = "Southeast Asia",
                lat = 1.3521,
                lon = 103.8198,
                baseAvail = 72.4f,
                baseSignal = -89f,
                baseLatency = 148f,
                baseLoss = 4.60f,
                connections = 740,
                bandwidth = 390f,
                uptimeHours = 312,
                peers = listOf("STN-TOK-04", "STN-SYD-06", "STN-DXB-09"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-SYD-06",
                name = "Sydney Coastal Node",
                region = "Oceania",
                lat = -33.8688,
                lon = 151.2093,
                baseAvail = 95.6f,
                baseSignal = -67f,
                baseLatency = 38f,
                baseLoss = 0.35f,
                connections = 980,
                bandwidth = 760f,
                uptimeHours = 1140,
                peers = listOf("STN-SIN-05"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-SFO-07",
                name = "San Francisco Bay Node",
                region = "North America West",
                lat = 37.7749,
                lon = -122.4194,
                baseAvail = 97.9f,
                baseSignal = -61f,
                baseLatency = 26f,
                baseLoss = 0.15f,
                connections = 1710,
                bandwidth = 990f,
                uptimeHours = 1650,
                peers = listOf("STN-TOR-10", "STN-TOK-04"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-SAO-08",
                name = "Sao Paulo Metro Relay",
                region = "South America",
                lat = -23.5505,
                lon = -46.6333,
                baseAvail = 87.2f,
                baseSignal = -76f,
                baseLatency = 92f,
                baseLoss = 1.45f,
                connections = 890,
                bandwidth = 540f,
                uptimeHours = 510,
                peers = listOf("STN-NYC-01"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-DXB-09",
                name = "Dubai Marina Node",
                region = "Middle East",
                lat = 25.2048,
                lon = 55.2708,
                baseAvail = 94.8f,
                baseSignal = -68f,
                baseLatency = 42f,
                baseLoss = 0.44f,
                connections = 1320,
                bandwidth = 820f,
                uptimeHours = 890,
                peers = listOf("STN-FRA-03", "STN-SIN-05"),
                nowMs = now
            ),
            buildSeedStation(
                id = "STN-TOR-10",
                name = "Toronto Waterfront Relay",
                region = "North America North",
                lat = 43.6532,
                lon = -79.3832,
                baseAvail = 98.0f,
                baseSignal = -63f,
                baseLatency = 22f,
                baseLoss = 0.14f,
                connections = 1280,
                bandwidth = 870f,
                uptimeHours = 1340,
                peers = listOf("STN-NYC-01", "STN-SFO-07"),
                nowMs = now
            )
        ).map { applyStatus(it, settings) }

        val links = buildLinks(stations)
        val zones = buildZones(stations)

        val initialAlerts = listOf(
            CommunicationAlert(
                id = "ALT-9041",
                stationId = "STN-SIN-05",
                stationName = "Singapore Harbour Hub",
                severity = AlertSeverity.CRITICAL,
                title = "Availability Below 75% Threshold",
                description = "Synthetic packet loss surged to 4.6% with 148ms round-trip latency across Southeast Asia trunk.",
                timestamp = formatUtcTime(now - 90_000),
                availabilityAtAlert = 72.4f
            ),
            CommunicationAlert(
                id = "ALT-9040",
                stationId = "STN-FRA-03",
                stationName = "Frankfurt Exchange Node",
                severity = AlertSeverity.HIGH,
                title = "Signal Attenuation Detected",
                description = "Simulated RF carrier dropped to -78 dBm; automatic backup routing engaged.",
                timestamp = formatUtcTime(now - 240_000),
                availabilityAtAlert = 84.5f
            ),
            CommunicationAlert(
                id = "ALT-9039",
                stationId = "STN-SAO-08",
                stationName = "Sao Paulo Metro Relay",
                severity = AlertSeverity.MEDIUM,
                title = "Latency Spike Above 90ms",
                description = "Trans-Atlantic hop experiencing elevated jitter in synthetic telemetry simulation.",
                timestamp = formatUtcTime(now - 480_000),
                availabilityAtAlert = 87.2f
            ),
            CommunicationAlert(
                id = "ALT-9038",
                stationId = "STN-LON-02",
                stationName = "London Docklands Relay",
                severity = AlertSeverity.LOW,
                title = "Routine Failover Health Check",
                description = "Scheduled redundancy switchover completed with 0.28% transient frame loss.",
                timestamp = formatUtcTime(now - 820_000),
                availabilityAtAlert = 96.8f,
                acknowledged = true
            )
        )

        val initialIncidents = listOf(
            SocIncident(
                id = "INC-2026-118",
                title = "Southeast Asia Mesh Attenuation",
                stationId = "STN-SIN-05",
                region = "Southeast Asia",
                severity = AlertSeverity.CRITICAL,
                status = IncidentStatus.INVESTIGATING,
                startedAt = formatUtcTime(now - 360_000),
                slaMinutesRemaining = 18,
                summary = "Simulated atmospheric fade and congestion affecting Singapore Harbour Hub uplink availability.",
                timelineNotes = listOf(
                    "Automated alert triggered when availability dropped below 80%.",
                    "Traffic re-weighted toward Tokyo Bay Telemetry and Dubai Marina Node."
                )
            ),
            SocIncident(
                id = "INC-2026-117",
                title = "Central Europe Carrier Drift",
                stationId = "STN-FRA-03",
                region = "Europe Central",
                severity = AlertSeverity.HIGH,
                status = IncidentStatus.MITIGATED,
                startedAt = formatUtcTime(now - 1_200_000),
                slaMinutesRemaining = 42,
                summary = "Elevated packet loss at Frankfurt Exchange Node mitigated via secondary fiber path.",
                timelineNotes = listOf(
                    "Detected -78 dBm signal floor drift.",
                    "Secondary peer routing stabilized throughput at 610 Mbps."
                )
            )
        )

        val initialFeed = listOf(
            IntelligenceFeedItem(
                id = "INTEL-01",
                timestamp = formatUtcTime(now - 45_000),
                tag = "ANOMALY ENGINE",
                headline = "STN-SIN-05 availability 21.8% below regional baseline",
                detail = "Demo telemetry model recommends rerouting APAC bursts via STN-TOK-04 until packet loss normalizes under 1.0%.",
                severity = AlertSeverity.CRITICAL
            ),
            IntelligenceFeedItem(
                id = "INTEL-02",
                timestamp = formatUtcTime(now - 180_000),
                tag = "MESH OPTIMIZER",
                headline = "North Atlantic corridor operating at 98.1% composite health",
                detail = "NYC-LON-TOR triangular redundancy maintains sub-32ms latency across 4,740 simulated connections.",
                severity = AlertSeverity.LOW
            ),
            IntelligenceFeedItem(
                id = "INTEL-03",
                timestamp = formatUtcTime(now - 390_000),
                tag = "FORECAST",
                headline = "Simulated congestion window clearing over Europe Central",
                detail = "Frankfurt Exchange Node recovery trend shows +1.4% availability gain over last 4 polling intervals.",
                severity = AlertSeverity.MEDIUM
            )
        )

        val subsystems = listOf(
            SystemSubsystemHealth("Telemetry Stream Engine", "ONLINE", 34f, 12, true),
            SystemSubsystemHealth("OpenStreetMap Geo Layer", "ONLINE", 28f, 41, true),
            SystemSubsystemHealth("Firebase AI Logic Pipeline", "READY", 19f, 185, true),
            SystemSubsystemHealth("Alert Threshold Evaluator", "ACTIVE", 42f, 8, true),
            SystemSubsystemHealth("CSV Export & Audit Bus", "READY", 11f, 5, true)
        )

        val signalHist = stations.first().history.indices.map { idx ->
            stations.map { it.history[idx].signalStrengthDbm }.average().toFloat()
        }
        val availHist = stations.first().history.indices.map { idx ->
            stations.map { it.history[idx].availabilityPercent }.average().toFloat()
        }
        val connHist = List(12) { idx ->
            12400 + (idx * 65) + Random.nextInt(-180, 220)
        }

        val globalTimestamps = stations.first().history.map { it.timestampLabel }

        return SocDashboardState(
            stations = stations,
            links = links,
            interruptionZones = zones,
            alerts = initialAlerts,
            incidents = initialIncidents,
            intelligenceFeed = initialFeed,
            subsystems = subsystems,
            globalSignalHistory = signalHist,
            globalAvailabilityHistory = availHist,
            globalConnectionHistory = connHist,
            globalTimestamps = globalTimestamps,
            selectedStationId = "STN-SIN-05",
            liveDateLabel = formatLocalDate(now),
            liveClockLocal = formatLocalTime(now),
            liveClockUtc = "${formatUtcTime(now)} UTC",
            nextTickInSeconds = settings.updateIntervalSeconds,
            lastTickTimestamp = "${formatUtcTime(now)} UTC"
        )
    }

    fun stepSimulation(
        current: SocDashboardState,
        forceOutageOnStationId: String? = null
    ): SocDashboardState {
        val now = System.currentTimeMillis()
        val label = formatUtcTime(now)
        val settings = current.settings
        val newAlerts = current.alerts.toMutableList()
        val newFeed = current.intelligenceFeed.toMutableList()
        val newIncidents = current.incidents.toMutableList()

        val updatedStations = current.stations.map { st ->
            val forcedOutage = forceOutageOnStationId == st.id
            val availDelta = when {
                forcedOutage -> -26f
                st.status == StationStatus.INTERRUPTED -> Random.nextFloat() * 6f - 2.2f
                st.status == StationStatus.DEGRADED -> Random.nextFloat() * 5f - 2.0f
                else -> Random.nextFloat() * 2.4f - 1.25f
            }
            val nextAvail = (st.availabilityPercent + availDelta).coerceIn(58f, 99.8f)

            val signalDelta = when {
                forcedOutage -> -18f
                else -> Random.nextFloat() * 3.4f - 1.7f
            }
            val nextSignal = (st.signalStrengthDbm + signalDelta).coerceIn(-98f, -52f)

            val latencyTarget = when {
                nextAvail < 78f -> 135f + Random.nextFloat() * 45f
                nextAvail < settings.availabilityAlertThreshold -> 82f + Random.nextFloat() * 28f
                else -> 20f + Random.nextFloat() * 25f
            }
            val nextLatency = ((st.latencyMs * 0.55f) + (latencyTarget * 0.45f)).coerceIn(14f, 220f)

            val nextLoss = when {
                nextAvail < 78f -> (3.2f + Random.nextFloat() * 2.5f).coerceIn(0.05f, 8.5f)
                nextAvail < settings.availabilityAlertThreshold -> (1.1f + Random.nextFloat() * 1.4f)
                else -> (0.05f + Random.nextFloat() * 0.45f)
            }

            val connDelta = if (forcedOutage) -320 else Random.nextInt(-35, 42)
            val nextConns = (st.activeConnections + connDelta).coerceIn(250, 2600)
            val nextBw = ((nextAvail / 100f) * 1050f + Random.nextFloat() * 90f).coerceIn(180f, 1250f)

            val nextPoint = StationMetricPoint(
                timestampLabel = label,
                signalStrengthDbm = nextSignal,
                availabilityPercent = nextAvail,
                latencyMs = nextLatency,
                packetLossPercent = nextLoss
            )

            val updated = applyStatus(
                st.copy(
                    availabilityPercent = nextAvail,
                    signalStrengthDbm = nextSignal,
                    latencyMs = nextLatency,
                    packetLossPercent = nextLoss,
                    activeConnections = nextConns,
                    bandwidthMbps = nextBw,
                    history = (st.history.takeLast(15) + nextPoint)
                ),
                settings
            )

            val crossedDown =
                (st.availabilityPercent >= settings.availabilityAlertThreshold &&
                    updated.availabilityPercent < settings.availabilityAlertThreshold) ||
                    forcedOutage

            if (crossedDown) {
                val severity = if (updated.availabilityPercent < 78f) {
                    AlertSeverity.CRITICAL
                } else {
                    AlertSeverity.HIGH
                }
                val alertId = "ALT-${Random.nextInt(1000, 9999)}"
                newAlerts.add(
                    0,
                    CommunicationAlert(
                        id = alertId,
                        stationId = updated.id,
                        stationName = updated.name,
                        severity = severity,
                        title = if (forcedOutage) {
                            "Simulated Interruption Injected (${"%.1f".format(updated.availabilityPercent)}%)"
                        } else {
                            "Availability Dropped Below ${settings.availabilityAlertThreshold.roundToInt()}%"
                        },
                        description = "Live synthetic check recorded ${"%.1f".format(updated.availabilityPercent)}% availability, ${updated.latencyMs.roundToInt()}ms latency, ${"%.2f".format(updated.packetLossPercent)}% packet loss.",
                        timestamp = label,
                        availabilityAtAlert = updated.availabilityPercent
                    )
                )
                newFeed.add(
                    0,
                    IntelligenceFeedItem(
                        id = "INTEL-${Random.nextInt(100, 999)}",
                        timestamp = label,
                        tag = "ALERT TRIGGER",
                        headline = "${updated.id} shifted to ${updated.status.label}",
                        detail = "Simulated communication availability fell to ${"%.1f".format(updated.availabilityPercent)}%. Consider inspecting Geo Map links.",
                        severity = severity
                    )
                )
                if (severity == AlertSeverity.CRITICAL && newIncidents.none { it.stationId == updated.id && it.status != IncidentStatus.RESOLVED }) {
                    newIncidents.add(
                        0,
                        SocIncident(
                            id = "INC-2026-${Random.nextInt(120, 999)}",
                            title = "${updated.name} Outage Event",
                            stationId = updated.id,
                            region = updated.region,
                            severity = AlertSeverity.CRITICAL,
                            status = IncidentStatus.OPEN,
                            startedAt = label,
                            slaMinutesRemaining = 25,
                            summary = "Automatic SOC incident opened due to synthetic availability drop below 78%.",
                            timelineNotes = listOf("Incident auto-created from alert $alertId at $label UTC.")
                        )
                    )
                }
            }
            updated
        }

        val updatedSubsystems = current.subsystems.map { sub ->
            val nextLoad = (sub.loadPercent + Random.nextFloat() * 6f - 3f).coerceIn(8f, 78f)
            sub.copy(loadPercent = nextLoad)
        }

        val avgSignal = updatedStations.map { it.signalStrengthDbm }.average().toFloat()
        val avgAvail = updatedStations.map { it.availabilityPercent }.average().toFloat()
        val totalConns = updatedStations.sumOf { it.activeConnections }

        val updatedTimestamps = (current.globalTimestamps.takeLast(15) + label)

        return current.copy(
            stations = updatedStations,
            links = buildLinks(updatedStations),
            interruptionZones = buildZones(updatedStations),
            alerts = newAlerts.take(40),
            incidents = newIncidents.take(20),
            intelligenceFeed = newFeed.take(25),
            subsystems = updatedSubsystems,
            globalSignalHistory = (current.globalSignalHistory.takeLast(15) + avgSignal),
            globalAvailabilityHistory = (current.globalAvailabilityHistory.takeLast(15) + avgAvail),
            globalConnectionHistory = (current.globalConnectionHistory.takeLast(11) + totalConns),
            globalTimestamps = updatedTimestamps,
            liveDateLabel = formatLocalDate(now),
            liveClockLocal = formatLocalTime(now),
            liveClockUtc = "$label UTC",
            lastTickTimestamp = "$label UTC",
            tickCount = current.tickCount + 1
        )
    }

    private fun applyStatus(station: MonitoringStation, settings: SocSettings): MonitoringStation {
        val status = when {
            station.availabilityPercent < 78f || station.packetLossPercent > 3.5f -> StationStatus.INTERRUPTED
            station.availabilityPercent < settings.availabilityAlertThreshold ||
                station.latencyMs > settings.latencyWarningThresholdMs -> StationStatus.DEGRADED
            else -> StationStatus.OPERATIONAL
        }
        return station.copy(status = status)
    }

    private fun buildLinks(stations: List<MonitoringStation>): List<CommunicationLink> {
        val byId = stations.associateBy { it.id }
        val seen = mutableSetOf<String>()
        val result = mutableListOf<CommunicationLink>()
        stations.forEach { src ->
            src.linkPeerIds.forEach { dstId ->
                val pairKey = listOf(src.id, dstId).sorted().joinToString("-")
                if (seen.add(pairKey)) {
                    val dst = byId[dstId]
                    if (dst != null) {
                        val healthy = src.status == StationStatus.OPERATIONAL && dst.status == StationStatus.OPERATIONAL
                        result.add(
                            CommunicationLink(
                                id = "LNK-$pairKey",
                                sourceId = src.id,
                                targetId = dst.id,
                                throughputGbps = ((src.bandwidthMbps + dst.bandwidthMbps) / 200f).coerceIn(1.2f, 12f),
                                latencyMs = (src.latencyMs + dst.latencyMs) / 2f,
                                healthy = healthy
                            )
                        )
                    }
                }
            }
        }
        return result
    }

    private fun buildZones(stations: List<MonitoringStation>): List<InterruptionZone> {
        return stations
            .filter { it.status != StationStatus.OPERATIONAL }
            .map { st ->
                val isCritical = st.status == StationStatus.INTERRUPTED
                InterruptionZone(
                    id = "ZONE-${st.id}",
                    label = "${st.name} ${if (isCritical) "Interruption Zone" else "Degraded Sector"}",
                    centerLat = st.latitude,
                    centerLon = st.longitude,
                    radiusKm = if (isCritical) 480.0 else 300.0,
                    severity = if (isCritical) AlertSeverity.CRITICAL else AlertSeverity.HIGH,
                    affectedStationIds = listOf(st.id),
                    causeSummary = "Simulated DEMO DATA anomaly (${"%.1f".format(st.availabilityPercent)}% avail, ${"%.2f".format(st.packetLossPercent)}% loss)"
                )
            }
    }

    private fun buildSeedStation(
        id: String,
        name: String,
        region: String,
        lat: Double,
        lon: Double,
        baseAvail: Float,
        baseSignal: Float,
        baseLatency: Float,
        baseLoss: Float,
        connections: Int,
        bandwidth: Float,
        uptimeHours: Int,
        peers: List<String>,
        nowMs: Long
    ): MonitoringStation {
        val history = (11 downTo 0).map { step ->
            val ts = formatUtcTime(nowMs - step * 15_000L)
            val jitter = Random.nextFloat() * 2.2f - 1.1f
            StationMetricPoint(
                timestampLabel = ts,
                signalStrengthDbm = (baseSignal + jitter * 1.4f).coerceIn(-98f, -52f),
                availabilityPercent = (baseAvail + jitter).coerceIn(58f, 99.8f),
                latencyMs = (baseLatency + jitter * 4f).coerceIn(12f, 220f),
                packetLossPercent = (baseLoss + jitter * 0.15f).coerceIn(0.05f, 8.5f)
            )
        }
        return MonitoringStation(
            id = id,
            name = name,
            region = region,
            latitude = lat,
            longitude = lon,
            status = StationStatus.OPERATIONAL,
            availabilityPercent = baseAvail,
            signalStrengthDbm = baseSignal,
            latencyMs = baseLatency,
            packetLossPercent = baseLoss,
            activeConnections = connections,
            bandwidthMbps = bandwidth,
            uptimeHours = uptimeHours,
            linkPeerIds = peers,
            history = history
        )
    }
}
