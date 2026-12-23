package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CadencePreferences
import com.example.model.ThemePreference
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.cadenceDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "cadence_preferences"
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
    val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
    val ROUNDS_BEFORE_LONG = intPreferencesKey("rounds_before_long")
    val AUTO_START_NEXT = booleanPreferencesKey("auto_start_next")
    val CHIME_ENABLED = booleanPreferencesKey("chime_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    val RAIN_VOLUME = floatPreferencesKey("rain_volume")
    val WIND_VOLUME = floatPreferencesKey("wind_volume")
    val BROWN_VOLUME = floatPreferencesKey("brown_volume")
    val BREATH_PRESET_ID = stringPreferencesKey("breath_preset_id")
    val TARGET_BREATH_CYCLES = intPreferencesKey("target_breath_cycles")
  }

  val preferences: Flow<CadencePreferences> =
    context.cadenceDataStore.data
      .catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
      }
      .map { prefs ->
        CadencePreferences(
          focusMinutes = (prefs[Keys.FOCUS_MINUTES] ?: 25).coerceIn(5, 90),
          shortBreakMinutes = (prefs[Keys.SHORT_BREAK_MINUTES] ?: 5).coerceIn(1, 30),
          longBreakMinutes = (prefs[Keys.LONG_BREAK_MINUTES] ?: 15).coerceIn(5, 60),
          roundsBeforeLongBreak = (prefs[Keys.ROUNDS_BEFORE_LONG] ?: 4).coerceIn(2, 8),
          autoStartNext = prefs[Keys.AUTO_START_NEXT] ?: false,
          chimeEnabled = prefs[Keys.CHIME_ENABLED] ?: true,
          hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
          themePreference = ThemePreference.fromStorage(prefs[Keys.THEME_PREFERENCE]),
          rainVolume = (prefs[Keys.RAIN_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
          windVolume = (prefs[Keys.WIND_VOLUME] ?: 0.2f).coerceIn(0f, 1f),
          brownVolume = (prefs[Keys.BROWN_VOLUME] ?: 0.3f).coerceIn(0f, 1f),
          selectedBreathPresetId = prefs[Keys.BREATH_PRESET_ID] ?: "box",
          targetBreathCycles = (prefs[Keys.TARGET_BREATH_CYCLES] ?: 5).coerceIn(2, 20),
        )
      }

  suspend fun updateFocusMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.FOCUS_MINUTES] = minutes.coerceIn(5, 90) }
  }

  suspend fun updateShortBreakMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.SHORT_BREAK_MINUTES] = minutes.coerceIn(1, 30) }
  }

  suspend fun updateLongBreakMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.LONG_BREAK_MINUTES] = minutes.coerceIn(5, 60) }
  }

  suspend fun updateRoundsBeforeLongBreak(rounds: Int) {
    context.cadenceDataStore.edit { it[Keys.ROUNDS_BEFORE_LONG] = rounds.coerceIn(2, 8) }
  }

  suspend fun updateAutoStartNext(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.AUTO_START_NEXT] = enabled }
  }

  suspend fun updateChimeEnabled(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.CHIME_ENABLED] = enabled }
  }

  suspend fun updateHapticsEnabled(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun updateThemePreference(theme: ThemePreference) {
    context.cadenceDataStore.edit { it[Keys.THEME_PREFERENCE] = theme.storageValue }
  }

  suspend fun updateRainVolume(volume: Float) {
    context.cadenceDataStore.edit { it[Keys.RAIN_VOLUME] = volume.coerceIn(0f, 1f) }
  }

  suspend fun updateWindVolume(volume: Float) {
    context.cadenceDataStore.edit { it[Keys.WIND_VOLUME] = volume.coerceIn(0f, 1f) }
  }

  suspend fun updateBrownVolume(volume: Float) {
    context.cadenceDataStore.edit { it[Keys.BROWN_VOLUME] = volume.coerceIn(0f, 1f) }
  }

  suspend fun updateBreathPreset(presetId: String) {
    context.cadenceDataStore.edit { it[Keys.BREATH_PRESET_ID] = presetId }
  }

  suspend fun updateTargetBreathCycles(cycles: Int) {
    context.cadenceDataStore.edit { it[Keys.TARGET_BREATH_CYCLES] = cycles.coerceIn(2, 20) }
  }
}
