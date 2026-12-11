package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.CommunicationAlert
import com.example.model.MonitoringStation
import com.example.model.SocDashboardState
import com.example.model.SocIncident
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ReportType(val title: String, val filePrefix: String) {
    STATIONS_TELEMETRY("Stations Telemetry CSV", "signal_shield_stations"),
    ALERTS_LOG("Communication Alerts CSV", "signal_shield_alerts"),
    INCIDENTS_LOG("SOC Incidents CSV", "signal_shield_incidents"),
    FULL_SOC_BUNDLE("Full SOC Operations Report CSV", "signal_shield_full_report")
}

object CsvExportHelper {

    fun buildCsvContent(type: ReportType, state: SocDashboardState): String {
        val generatedAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        return when (type) {
            ReportType.STATIONS_TELEMETRY -> buildStationsCsv(state.stations, generatedAt)
            ReportType.ALERTS_LOG -> buildAlertsCsv(state.alerts, generatedAt)
            ReportType.INCIDENTS_LOG -> buildIncidentsCsv(state.incidents, generatedAt)
            ReportType.FULL_SOC_BUNDLE -> buildFullCsv(state, generatedAt)
        }
    }

    private fun buildStationsCsv(stations: List<MonitoringStation>, generatedAt: String): String {
        val sb = StringBuilder()
        sb.appendLine("# SIGNAL SHIELD - SYNTHETIC DEMO DATA EXPORT ($generatedAt)")
        sb.appendLine("station_id,name,region,latitude,longitude,status,availability_pct,signal_dbm,latency_ms,packet_loss_pct,active_connections,bandwidth_mbps")
        stations.forEach { s ->
            sb.appendLine(
                "${escape(s.id)},${escape(s.name)},${escape(s.region)},${s.latitude},${s.longitude}," +
                    "${escape(s.status.label)},${"%.2f".format(Locale.US, s.availabilityPercent)}," +
                    "${"%.1f".format(Locale.US, s.signalStrengthDbm)},${"%.1f".format(Locale.US, s.latencyMs)}," +
                    "${"%.2f".format(Locale.US, s.packetLossPercent)},${s.activeConnections}," +
                    "${"%.1f".format(Locale.US, s.bandwidthMbps)}"
            )
        }
        return sb.toString()
    }

    private fun buildAlertsCsv(alerts: List<CommunicationAlert>, generatedAt: String): String {
        val sb = StringBuilder()
        sb.appendLine("# SIGNAL SHIELD ALERTS LOG - SYNTHETIC DEMO DATA ($generatedAt)")
        sb.appendLine("alert_id,station_id,station_name,severity,title,description,timestamp,availability_pct,acknowledged")
        alerts.forEach { a ->
            sb.appendLine(
                "${escape(a.id)},${escape(a.stationId)},${escape(a.stationName)}," +
                    "${escape(a.severity.label)},${escape(a.title)},${escape(a.description)}," +
                    "${escape(a.timestamp)},${"%.2f".format(Locale.US, a.availabilityAtAlert)},${a.acknowledged}"
            )
        }
        return sb.toString()
    }

    private fun buildIncidentsCsv(incidents: List<SocIncident>, generatedAt: String): String {
        val sb = StringBuilder()
        sb.appendLine("# SIGNAL SHIELD INCIDENTS LOG - SYNTHETIC DEMO DATA ($generatedAt)")
        sb.appendLine("incident_id,title,station_id,region,severity,status,started_at,sla_minutes_remaining,summary")
        incidents.forEach { inc ->
            sb.appendLine(
                "${escape(inc.id)},${escape(inc.title)},${escape(inc.stationId)},${escape(inc.region)}," +
                    "${escape(inc.severity.label)},${escape(inc.status.label)},${escape(inc.startedAt)}," +
                    "${inc.slaMinutesRemaining},${escape(inc.summary)}"
            )
        }
        return sb.toString()
    }

    private fun buildFullCsv(state: SocDashboardState, generatedAt: String): String {
        val sb = StringBuilder()
        sb.appendLine("# SIGNAL SHIELD FULL SOC EXECUTIVE REPORT (DEMO DATA) - $generatedAt")
        sb.appendLine("# Summary: Active=${state.activeStationsCount}/${state.stations.size}, AvgAvailability=${"%.1f".format(Locale.US, state.averageAvailability)}%, HealthScore=${"%.1f".format(Locale.US, state.systemHealthScore)}%")
        sb.appendLine()
        sb.append(buildStationsCsv(state.stations, generatedAt))
        sb.appendLine()
        sb.append(buildAlertsCsv(state.alerts, generatedAt))
        sb.appendLine()
        sb.append(buildIncidentsCsv(state.incidents, generatedAt))
        return sb.toString()
    }

    private fun escape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun shareCsvReport(context: Context, type: ReportType, state: SocDashboardState): Result<String> {
        return runCatching {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(reportsDir, "${type.filePrefix}_$timestamp.csv")
            val csv = buildCsvContent(type, state)
            file.writeText(csv)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                this.type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Signal Shield - ${type.title} (Demo Telemetry)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export ${type.title}")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            file.name
        }
    }
}
