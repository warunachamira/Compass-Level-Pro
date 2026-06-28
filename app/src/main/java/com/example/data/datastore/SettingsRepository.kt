package com.example.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val THEME_MODE = intPreferencesKey("theme_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val TRUE_NORTH = booleanPreferencesKey("true_north")
        val BUBBLE_SENSITIVITY = floatPreferencesKey("bubble_sensitivity")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val themeModeFlow: Flow<Int> = dataStore.data.map { it[THEME_MODE] ?: 0 } // 0: System, 1: Light, 2: Dark
    val keepScreenOnFlow: Flow<Boolean> = dataStore.data.map { it[KEEP_SCREEN_ON] ?: false }
    val trueNorthFlow: Flow<Boolean> = dataStore.data.map { it[TRUE_NORTH] ?: false }
    val bubbleSensitivityFlow: Flow<Float> = dataStore.data.map { it[BUBBLE_SENSITIVITY] ?: 1f }
    val vibrationEnabledFlow: Flow<Boolean> = dataStore.data.map { it[VIBRATION_ENABLED] ?: true }
    val soundEnabledFlow: Flow<Boolean> = dataStore.data.map { it[SOUND_ENABLED] ?: false }

    suspend fun updateThemeMode(mode: Int) {
        dataStore.edit { it[THEME_MODE] = mode }
    }

    suspend fun updateKeepScreenOn(keepOn: Boolean) {
        dataStore.edit { it[KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun updateTrueNorth(trueNorth: Boolean) {
        dataStore.edit { it[TRUE_NORTH] = trueNorth }
    }

    suspend fun updateBubbleSensitivity(sensitivity: Float) {
        dataStore.edit { it[BUBBLE_SENSITIVITY] = sensitivity }
    }

    suspend fun updateVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[VIBRATION_ENABLED] = enabled }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[SOUND_ENABLED] = enabled }
    }
}
