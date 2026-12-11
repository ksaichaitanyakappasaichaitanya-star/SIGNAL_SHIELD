package com.example

import com.example.data.CsvExportHelper
import com.example.data.ReportType
import com.example.data.SocTelemetryGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun initial_state_contains_10_valid_stations_and_links() {
        val state = SocTelemetryGenerator.createInitialState()
        assertEquals(10, state.stations.size)
        assertTrue(state.links.isNotEmpty())
        assertTrue(state.alerts.isNotEmpty())
        assertTrue(state.stations.all { it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 })
    }

    @Test
    fun simulated_outage_generates_alert_and_interruption_zone() {
        val initial = SocTelemetryGenerator.createInitialState()
        val initialAlertCount = initial.alerts.size
        val next = SocTelemetryGenerator.stepSimulation(initial, forceOutageOnStationId = "STN-NYC-01")
        assertTrue(next.alerts.size > initialAlertCount)
        assertTrue(next.interruptionZones.any { "STN-NYC-01" in it.affectedStationIds })
    }

    @Test
    fun csv_export_includes_demo_data_header_and_station_rows() {
        val state = SocTelemetryGenerator.createInitialState()
        val csv = CsvExportHelper.buildCsvContent(ReportType.STATIONS_TELEMETRY, state)
        assertTrue(csv.contains("DEMO DATA"))
        assertTrue(csv.contains("STN-NYC-01"))
        assertTrue(csv.contains("STN-SIN-05"))
    }
}
