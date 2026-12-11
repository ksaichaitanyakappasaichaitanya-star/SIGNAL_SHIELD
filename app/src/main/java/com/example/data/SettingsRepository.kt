package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SocSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.socSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "signal_shield_settings"
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val LIVE_SIMULATION = booleanPreferencesKey("live_simulation")
        val UPDATE_INTERVAL_SEC = intPreferencesKey("update_interval_sec")
        val AVAILABILITY_THRESHOLD = floatPreferencesKey("availability_threshold")
        val LATENCY_THRESHOLD = floatPreferencesKey("latency_threshold")
        val DARK_MAP_TILES = booleanPreferencesKey("dark_map_tiles")
    }

    val settingsFlow: Flow<SocSettings> = context.socSettingsDataStore.data.map { prefs ->
        SocSettings(
            liveSimulationEnabled = prefs[Keys.LIVE_SIMULATION] ?: true,
            updateIntervalSeconds = prefs[Keys.UPDATE_INTERVAL_SEC] ?: 2,
            availabilityAlertThreshold = prefs[Keys.AVAILABILITY_THRESHOLD] ?: 88f,
            latencyWarningThresholdMs = prefs[Keys.LATENCY_THRESHOLD] ?: 95f,
            darkMapTilesDefault = prefs[Keys.DARK_MAP_TILES] ?: true
        )
    }

    suspend fun updateSettings(transform: (SocSettings) -> SocSettings) {
        context.socSettingsDataStore.edit { prefs ->
            val current = SocSettings(
                liveSimulationEnabled = prefs[Keys.LIVE_SIMULATION] ?: true,
                updateIntervalSeconds = prefs[Keys.UPDATE_INTERVAL_SEC] ?: 2,
                availabilityAlertThreshold = prefs[Keys.AVAILABILITY_THRESHOLD] ?: 88f,
                latencyWarningThresholdMs = prefs[Keys.LATENCY_THRESHOLD] ?: 95f,
                darkMapTilesDefault = prefs[Keys.DARK_MAP_TILES] ?: true
            )
            val updated = transform(current)
            prefs[Keys.LIVE_SIMULATION] = updated.liveSimulationEnabled
            prefs[Keys.UPDATE_INTERVAL_SEC] = updated.updateIntervalSeconds
            prefs[Keys.AVAILABILITY_THRESHOLD] = updated.availabilityAlertThreshold
            prefs[Keys.LATENCY_THRESHOLD] = updated.latencyWarningThresholdMs
            prefs[Keys.DARK_MAP_TILES] = updated.darkMapTilesDefault
        }
    }
}
