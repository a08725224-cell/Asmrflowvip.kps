package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class ThemePreference(val storageValue: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromStorage(value: String?): ThemePreference =
      entries.firstOrNull { it.storageValue == value } ?: SYSTEM
  }
}

enum class TimerMode {
  FOCUS,
  SHORT_BREAK,
  LONG_BREAK,
}

enum class BreathPhase {
  READY,
  INHALE,
  HOLD,
  EXHALE,
  REST,
  COMPLETE,
}

data class BreathPreset(
  val id: String,
  @StringRes val titleRes: Int,
  @StringRes val patternRes: Int,
  @StringRes val descRes: Int,
  val inhaleSec: Int,
  val holdSec: Int,
  val exhaleSec: Int,
  val restSec: Int,
) {
  val totalCycleSec: Int
    get() = inhaleSec + holdSec + exhaleSec + restSec
}

val BreathPresets: List<BreathPreset> = listOf(
  BreathPreset(
    id = "box",
    titleRes = R.string.preset_box_title,
    patternRes = R.string.preset_box_pattern,
    descRes = R.string.preset_box_desc,
    inhaleSec = 4,
    holdSec = 4,
    exhaleSec = 4,
    restSec = 4,
  ),
  BreathPreset(
    id = "calm_478",
    titleRes = R.string.preset_calm_title,
    patternRes = R.string.preset_calm_pattern,
    descRes = R.string.preset_calm_desc,
    inhaleSec = 4,
    holdSec = 7,
    exhaleSec = 8,
    restSec = 0,
  ),
  BreathPreset(
    id = "resonance",
    titleRes = R.string.preset_resonance_title,
    patternRes = R.string.preset_resonance_pattern,
    descRes = R.string.preset_resonance_desc,
    inhaleSec = 5,
    holdSec = 0,
    exhaleSec = 5,
    restSec = 0,
  ),
  BreathPreset(
    id = "steady",
    titleRes = R.string.preset_energize_title,
    patternRes = R.string.preset_energize_pattern,
    descRes = R.string.preset_energize_desc,
    inhaleSec = 4,
    holdSec = 2,
    exhaleSec = 4,
    restSec = 2,
  ),
)

data class CadencePreferences(
  val focusMinutes: Int = 25,
  val shortBreakMinutes: Int = 5,
  val longBreakMinutes: Int = 15,
  val roundsBeforeLongBreak: Int = 4,
  val autoStartNext: Boolean = false,
  val chimeEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val rainVolume: Float = 0.45f,
  val windVolume: Float = 0.2f,
  val brownVolume: Float = 0.3f,
  val selectedBreathPresetId: String = "box",
  val targetBreathCycles: Int = 5,
)

data class SessionTotals(
  val focusSecondsCompleted: Int = 0,
  val blocksCompleted: Int = 0,
  val breathCyclesCompleted: Int = 0,
) {
  val focusMinutesDisplay: Int
    get() = focusSecondsCompleted / 60

  val isEmpty: Boolean
    get() = focusSecondsCompleted == 0 && blocksCompleted == 0 && breathCyclesCompleted == 0
}
