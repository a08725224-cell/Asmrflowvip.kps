package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.data.PreferencesRepository
import com.example.model.BreathPhase
import com.example.model.BreathPreset
import com.example.model.BreathPresets
import com.example.model.CadencePreferences
import com.example.model.SessionTotals
import com.example.model.ThemePreference
import com.example.model.TimerMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FocusUiState(
  val mode: TimerMode = TimerMode.FOCUS,
  val totalMillis: Long = 25L * 60L * 1000L,
  val remainingMillis: Long = 25L * 60L * 1000L,
  val isRunning: Boolean = false,
  val isCompleted: Boolean = false,
  val currentRound: Int = 1,
  val totalRounds: Int = 4,
  val intention: String = "",
) {
  val progress: Float
    get() = if (totalMillis <= 0L) 0f else (1f - remainingMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)

  val remainingSeconds: Int
    get() = ((remainingMillis + 999L) / 1000L).toInt().coerceAtLeast(0)

  val formattedTime: String
    get() {
      val secs = remainingSeconds
      val mins = secs / 60
      val remSecs = secs % 60
      return "%02d:%02d".format(mins, remSecs)
    }
}

data class BreatheUiState(
  val preset: BreathPreset = BreathPresets.first(),
  val phase: BreathPhase = BreathPhase.READY,
  val phaseProgress: Float = 0f,
  val secondsRemainingInPhase: Int = 0,
  val currentCycle: Int = 1,
  val targetCycles: Int = 5,
  val isRunning: Boolean = false,
) {
  /** Normalized expansion target [0f..1f] representing lung fullness */
  val orbExpansion: Float
    get() = when (phase) {
      BreathPhase.READY -> 0.25f
      BreathPhase.INHALE -> 0.20f + 0.80f * easeInOutSine(phaseProgress)
      BreathPhase.HOLD -> 1.0f
      BreathPhase.EXHALE -> 1.0f - 0.80f * easeInOutSine(phaseProgress)
      BreathPhase.REST -> 0.20f
      BreathPhase.COMPLETE -> 0.35f
    }

  private fun easeInOutSine(x: Float): Float {
    val clamped = x.coerceIn(0f, 1f)
    return (-(kotlin.math.cos(kotlin.math.PI * clamped) - 1.0) / 2.0).toFloat()
  }
}

sealed interface HapticCue {
  data object SoftTick : HapticCue
  data object PhaseShift : HapticCue
  data object Complete : HapticCue
}

class CadenceViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = PreferencesRepository(application)
  private val audioEngine = AmbientAudioEngine()

  val preferences: StateFlow<CadencePreferences> =
    prefsRepo.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = CadencePreferences(),
    )

  private val _focusState = MutableStateFlow(FocusUiState())
  val focusState: StateFlow<FocusUiState> = _focusState.asStateFlow()

  private val _breatheState = MutableStateFlow(BreatheUiState())
  val breatheState: StateFlow<BreatheUiState> = _breatheState.asStateFlow()

  private val _sessionTotals = MutableStateFlow(SessionTotals())
  val sessionTotals: StateFlow<SessionTotals> = _sessionTotals.asStateFlow()

  private val _isAmbiencePlaying = MutableStateFlow(false)
  val isAmbiencePlaying: StateFlow<Boolean> = _isAmbiencePlaying.asStateFlow()

  private val _hapticCue = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
  val hapticCue: SharedFlow<HapticCue> = _hapticCue.asSharedFlow()

  private var focusJob: Job? = null
  private var breatheJob: Job? = null
  private var lastFocusTickElapsed: Long = 0L
  private var accumulatedFocusMillis: Long = 0L
  private var lastBreathPhaseElapsed: Long = 0L
  private var breathePhaseDurationMs: Long = 4000L
  private var breathePhaseElapsedMs: Long = 0L

  init {
    viewModelScope.launch {
      prefsRepo.preferences.collect { prefs ->
        audioEngine.setVolumes(prefs.rainVolume, prefs.windVolume, prefs.brownVolume)

        // Sync focus duration when timer is idle and untouched
        _focusState.update { state ->
          if (!state.isRunning && state.remainingMillis == state.totalMillis && !state.isCompleted) {
            val dur = durationForMode(state.mode, prefs)
            state.copy(
              totalMillis = dur,
              remainingMillis = dur,
              totalRounds = prefs.roundsBeforeLongBreak,
              currentRound = state.currentRound.coerceIn(1, prefs.roundsBeforeLongBreak),
            )
          } else {
            state.copy(totalRounds = prefs.roundsBeforeLongBreak)
          }
        }

        // Sync breathing preset & target cycles when idle
        _breatheState.update { state ->
          val preset = BreathPresets.firstOrNull { it.id == prefs.selectedBreathPresetId } ?: BreathPresets.first()
          if (!state.isRunning && (state.phase == BreathPhase.READY || state.phase == BreathPhase.COMPLETE)) {
            state.copy(
              preset = preset,
              targetCycles = prefs.targetBreathCycles,
            )
          } else {
            state.copy(targetCycles = prefs.targetBreathCycles)
          }
        }
      }
    }
  }

  private fun durationForMode(mode: TimerMode, prefs: CadencePreferences): Long =
    when (mode) {
      TimerMode.FOCUS -> prefs.focusMinutes * 60_000L
      TimerMode.SHORT_BREAK -> prefs.shortBreakMinutes * 60_000L
      TimerMode.LONG_BREAK -> prefs.longBreakMinutes * 60_000L
    }

  // ---- Focus Timer Controls ----

  fun selectTimerMode(mode: TimerMode) {
    focusJob?.cancel()
    val dur = durationForMode(mode, preferences.value)
    _focusState.update {
      it.copy(
        mode = mode,
        totalMillis = dur,
        remainingMillis = dur,
        isRunning = false,
        isCompleted = false,
      )
    }
    emitHaptic(HapticCue.SoftTick)
  }

  fun toggleFocusTimer() {
    val current = _focusState.value
    if (current.isRunning) {
      pauseFocusTimer()
    } else {
      startFocusTimer()
    }
  }

  private fun startFocusTimer() {
    val current = _focusState.value
    val startRemaining = if (current.isCompleted || current.remainingMillis <= 0L) {
      durationForMode(current.mode, preferences.value)
    } else {
      current.remainingMillis
    }

    val total = if (current.isCompleted) startRemaining else current.totalMillis
    _focusState.update {
      it.copy(
        totalMillis = total,
        remainingMillis = startRemaining,
        isRunning = true,
        isCompleted = false,
      )
    }
    emitHaptic(HapticCue.SoftTick)

    lastFocusTickElapsed = SystemClock.elapsedRealtime()
    focusJob?.cancel()
    focusJob = viewModelScope.launch {
      while (_focusState.value.isRunning) {
        delay(100L)
        val now = SystemClock.elapsedRealtime()
        val delta = (now - lastFocusTickElapsed).coerceAtLeast(0L)
        lastFocusTickElapsed = now

        val cur = _focusState.value
        val nextRemaining = (cur.remainingMillis - delta).coerceAtLeast(0L)

        if (cur.mode == TimerMode.FOCUS) {
          accumulatedFocusMillis += delta
          if (accumulatedFocusMillis >= 1000L) {
            val wholeSecs = (accumulatedFocusMillis / 1000L).toInt()
            accumulatedFocusMillis %= 1000L
            _sessionTotals.update { it.copy(focusSecondsCompleted = it.focusSecondsCompleted + wholeSecs) }
          }
        }

        if (nextRemaining <= 0L) {
          onFocusPhaseFinished()
          break
        } else {
          _focusState.update { it.copy(remainingMillis = nextRemaining) }
        }
      }
    }
  }

  private fun pauseFocusTimer() {
    focusJob?.cancel()
    _focusState.update { it.copy(isRunning = false) }
    emitHaptic(HapticCue.SoftTick)
  }

  fun resetFocusTimer() {
    focusJob?.cancel()
    val prefs = preferences.value
    val dur = durationForMode(_focusState.value.mode, prefs)
    _focusState.update {
      it.copy(
        totalMillis = dur,
        remainingMillis = dur,
        isRunning = false,
        isCompleted = false,
      )
    }
    emitHaptic(HapticCue.SoftTick)
  }

  fun skipFocusPhase() {
    focusJob?.cancel()
    advanceToNextPhase(autoStart = false)
    emitHaptic(HapticCue.PhaseShift)
  }

  private fun onFocusPhaseFinished() {
    val prefs = preferences.value
    val completedMode = _focusState.value.mode
    if (completedMode == TimerMode.FOCUS) {
      _sessionTotals.update { it.copy(blocksCompleted = it.blocksCompleted + 1) }
    }
    if (prefs.chimeEnabled) {
      audioEngine.playChime()
    }
    emitHaptic(HapticCue.Complete)
    advanceToNextPhase(autoStart = prefs.autoStartNext)
  }

  private fun advanceToNextPhase(autoStart: Boolean) {
    val prefs = preferences.value
    val cur = _focusState.value
    val nextMode: TimerMode
    val nextRound: Int

    if (cur.mode == TimerMode.FOCUS) {
      if (cur.currentRound >= prefs.roundsBeforeLongBreak) {
        nextMode = TimerMode.LONG_BREAK
        nextRound = cur.currentRound
      } else {
        nextMode = TimerMode.SHORT_BREAK
        nextRound = cur.currentRound
      }
    } else if (cur.mode == TimerMode.LONG_BREAK) {
      nextMode = TimerMode.FOCUS
      nextRound = 1
    } else {
      nextMode = TimerMode.FOCUS
      nextRound = (cur.currentRound % prefs.roundsBeforeLongBreak) + 1
    }

    val dur = durationForMode(nextMode, prefs)
    _focusState.update {
      it.copy(
        mode = nextMode,
        totalMillis = dur,
        remainingMillis = dur,
        currentRound = nextRound,
        totalRounds = prefs.roundsBeforeLongBreak,
        isRunning = false,
        isCompleted = false,
      )
    }
    if (autoStart) {
      startFocusTimer()
    }
  }

  fun updateIntention(text: String) {
    _focusState.update { it.copy(intention = text.trim().take(60)) }
  }

  // ---- Breathing Pacer Controls ----

  fun selectBreathPreset(presetId: String) {
    breatheJob?.cancel()
    val preset = BreathPresets.firstOrNull { it.id == presetId } ?: BreathPresets.first()
    _breatheState.update {
      it.copy(
        preset = preset,
        phase = BreathPhase.READY,
        phaseProgress = 0f,
        secondsRemainingInPhase = 0,
        currentCycle = 1,
        isRunning = false,
      )
    }
    viewModelScope.launch { prefsRepo.updateBreathPreset(preset.id) }
    emitHaptic(HapticCue.SoftTick)
  }

  fun setTargetBreathCycles(cycles: Int) {
    val clamped = cycles.coerceIn(2, 20)
    _breatheState.update { it.copy(targetCycles = clamped) }
    viewModelScope.launch { prefsRepo.updateTargetBreathCycles(clamped) }
    emitHaptic(HapticCue.SoftTick)
  }

  fun toggleBreathe() {
    if (_breatheState.value.isRunning) {
      pauseBreathe()
    } else {
      startBreathe()
    }
  }

  private fun startBreathe() {
    val cur = _breatheState.value
    val isFresh = cur.phase == BreathPhase.READY || cur.phase == BreathPhase.COMPLETE
    if (isFresh) {
      val initialPhase = BreathPhase.INHALE
      breathePhaseDurationMs = cur.preset.inhaleSec * 1000L
      breathePhaseElapsedMs = 0L
      _breatheState.update {
        it.copy(
          phase = initialPhase,
          phaseProgress = 0f,
          secondsRemainingInPhase = cur.preset.inhaleSec,
          currentCycle = 1,
          isRunning = true,
        )
      }
      emitHaptic(HapticCue.PhaseShift)
    } else {
      _breatheState.update { it.copy(isRunning = true) }
      emitHaptic(HapticCue.SoftTick)
    }

    lastBreathPhaseElapsed = SystemClock.elapsedRealtime()
    breatheJob?.cancel()
    breatheJob = viewModelScope.launch {
      while (_breatheState.value.isRunning) {
        delay(33L)
        val now = SystemClock.elapsedRealtime()
        val delta = (now - lastBreathPhaseElapsed).coerceAtLeast(0L)
        lastBreathPhaseElapsed = now
        breathePhaseElapsedMs += delta

        if (breathePhaseElapsedMs >= breathePhaseDurationMs) {
          advanceBreathPhase()
        } else {
          val progress = (breathePhaseElapsedMs.toFloat() / breathePhaseDurationMs.toFloat()).coerceIn(0f, 1f)
          val secsLeft = (((breathePhaseDurationMs - breathePhaseElapsedMs) + 999L) / 1000L).toInt().coerceAtLeast(1)
          _breatheState.update {
            it.copy(
              phaseProgress = progress,
              secondsRemainingInPhase = secsLeft,
            )
          }
        }
      }
    }
  }

  private fun advanceBreathPhase() {
    val cur = _breatheState.value
    val p = cur.preset
    val sequence = buildList {
      if (p.inhaleSec > 0) add(BreathPhase.INHALE to p.inhaleSec)
      if (p.holdSec > 0) add(BreathPhase.HOLD to p.holdSec)
      if (p.exhaleSec > 0) add(BreathPhase.EXHALE to p.exhaleSec)
      if (p.restSec > 0) add(BreathPhase.REST to p.restSec)
    }
    if (sequence.isEmpty()) return

    val currentIdx = sequence.indexOfFirst { it.first == cur.phase }.coerceAtLeast(0)
    val nextIdx = (currentIdx + 1) % sequence.size
    val completedCycle = nextIdx == 0

    if (completedCycle) {
      _sessionTotals.update { it.copy(breathCyclesCompleted = it.breathCyclesCompleted + 1) }
      if (cur.currentCycle >= cur.targetCycles) {
        breatheJob?.cancel()
        if (preferences.value.chimeEnabled) {
          audioEngine.playChime()
        }
        emitHaptic(HapticCue.Complete)
        _breatheState.update {
          it.copy(
            phase = BreathPhase.COMPLETE,
            phaseProgress = 1f,
            secondsRemainingInPhase = 0,
            isRunning = false,
          )
        }
        return
      }
    }

    val (nextPhase, nextSec) = sequence[nextIdx]
    breathePhaseDurationMs = nextSec * 1000L
    breathePhaseElapsedMs = 0L
    emitHaptic(HapticCue.PhaseShift)
    _breatheState.update {
      it.copy(
        phase = nextPhase,
        phaseProgress = 0f,
        secondsRemainingInPhase = nextSec,
        currentCycle = if (completedCycle) cur.currentCycle + 1 else cur.currentCycle,
      )
    }
  }

  private fun pauseBreathe() {
    breatheJob?.cancel()
    _breatheState.update { it.copy(isRunning = false) }
    emitHaptic(HapticCue.SoftTick)
  }

  fun resetBreathe() {
    breatheJob?.cancel()
    breathePhaseElapsedMs = 0L
    _breatheState.update {
      it.copy(
        phase = BreathPhase.READY,
        phaseProgress = 0f,
        secondsRemainingInPhase = 0,
        currentCycle = 1,
        isRunning = false,
      )
    }
    emitHaptic(HapticCue.SoftTick)
  }

  // ---- Audio & Settings ----

  fun toggleAmbience() {
    if (_isAmbiencePlaying.value) {
      audioEngine.stopAmbience()
      _isAmbiencePlaying.value = false
    } else {
      val prefs = preferences.value
      audioEngine.setVolumes(prefs.rainVolume, prefs.windVolume, prefs.brownVolume)
      audioEngine.startAmbience()
      _isAmbiencePlaying.value = true
    }
    emitHaptic(HapticCue.SoftTick)
  }

  fun testChime() {
    audioEngine.playChime()
    emitHaptic(HapticCue.Complete)
  }

  fun setRainVolume(volume: Float) {
    val v = volume.coerceIn(0f, 1f)
    audioEngine.setVolumes(v, preferences.value.windVolume, preferences.value.brownVolume)
    viewModelScope.launch { prefsRepo.updateRainVolume(v) }
  }

  fun setWindVolume(volume: Float) {
    val v = volume.coerceIn(0f, 1f)
    audioEngine.setVolumes(preferences.value.rainVolume, v, preferences.value.brownVolume)
    viewModelScope.launch { prefsRepo.updateWindVolume(v) }
  }

  fun setBrownVolume(volume: Float) {
    val v = volume.coerceIn(0f, 1f)
    audioEngine.setVolumes(preferences.value.rainVolume, preferences.value.windVolume, v)
    viewModelScope.launch { prefsRepo.updateBrownVolume(v) }
  }

  fun updateFocusMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateFocusMinutes(minutes) }
  }

  fun updateShortBreakMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateShortBreakMinutes(minutes) }
  }

  fun updateLongBreakMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.updateLongBreakMinutes(minutes) }
  }

  fun updateRoundsBeforeLongBreak(rounds: Int) {
    viewModelScope.launch { prefsRepo.updateRoundsBeforeLongBreak(rounds) }
  }

  fun updateAutoStartNext(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateAutoStartNext(enabled) }
  }

  fun updateChimeEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateChimeEnabled(enabled) }
  }

  fun updateHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateHapticsEnabled(enabled) }
  }

  fun updateThemePreference(theme: ThemePreference) {
    viewModelScope.launch { prefsRepo.updateThemePreference(theme) }
  }

  fun resetSessionTotals() {
    accumulatedFocusMillis = 0L
    _sessionTotals.value = SessionTotals()
    emitHaptic(HapticCue.SoftTick)
  }

  private fun emitHaptic(cue: HapticCue) {
    if (preferences.value.hapticsEnabled) {
      _hapticCue.tryEmit(cue)
    }
  }

  override fun onCleared() {
    focusJob?.cancel()
    breatheJob?.cancel()
    audioEngine.release()
    super.onCleared()
  }
}
