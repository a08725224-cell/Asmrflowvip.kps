package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Procedural real-time ambient soundscape and chime synthesizer backed by [AudioTrack].
 * Generates warm rain, forest wind swells, deep brown noise, and a harmonic singing bowl bell
 * entirely on-device with zero network or bundled audio files required.
 */
class AmbientAudioEngine {

  private val sampleRate = 22050
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  @Volatile private var rainVolume: Float = 0.45f
  @Volatile private var windVolume: Float = 0.2f
  @Volatile private var brownVolume: Float = 0.3f
  @Volatile private var playing: Boolean = false

  private var ambienceJob: Job? = null
  private var chimeJob: Job? = null

  fun setVolumes(rain: Float, wind: Float, brown: Float) {
    rainVolume = rain.coerceIn(0f, 1f)
    windVolume = wind.coerceIn(0f, 1f)
    brownVolume = brown.coerceIn(0f, 1f)
  }

  fun startAmbience() {
    if (playing) return
    playing = true
    ambienceJob = scope.launch {
      val minBuf = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(2048)
      val chunkFrames = 1024
      val buffer = ShortArray(chunkFrames)

      val track = runCatching {
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setSampleRate(sampleRate)
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(minBuf * 2)
          .setTransferMode(AudioTrack.MODE_STREAM)
          .build()
      }.getOrNull() ?: run {
        playing = false
        return@launch
      }

      try {
        track.play()
        val rng = Random(System.nanoTime())

        // Rain filter state (soft pink-ish filtered noise)
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0

        // Wind filter state
        var windLp = 0.0
        var windLp2 = 0.0

        // Brown noise integrator state
        var brown = 0.0

        var sampleIndex = 0L
        var masterFade = 0.0

        while (isActive && playing) {
          val targetRain = rainVolume.toDouble()
          val targetWind = windVolume.toDouble()
          val targetBrown = brownVolume.toDouble()

          for (i in 0 until chunkFrames) {
            val white = rng.nextDouble() * 2.0 - 1.0
            val t = sampleIndex.toDouble() / sampleRate

            // Warm rain (Paul Kellet simplified pink approximation)
            b0 = 0.997 * b0 + white * 0.029
            b1 = 0.985 * b1 + white * 0.032
            b2 = 0.950 * b2 + white * 0.048
            val rainRaw = (b0 + b1 + b2 + white * 0.08) * 1.35

            // Slow forest wind swell (double low-pass + slow LFO)
            val lfo = 0.55 + 0.45 * sin(2.0 * PI * 0.085 * t + sin(2.0 * PI * 0.031 * t) * 1.1)
            windLp += (white - windLp) * 0.028
            windLp2 += (windLp - windLp2) * 0.018
            val windRaw = windLp2 * 4.2 * lfo

            // Deep brown noise hum with gentle leak so it never drifts
            brown = (brown + 0.02 * white) / 1.02
            val brownRaw = brown * 3.1

            // Smooth fade-in
            if (masterFade < 1.0) masterFade = (masterFade + 0.00018).coerceAtMost(1.0)

            val mixed =
              (rainRaw * targetRain * 0.52 +
                windRaw * targetWind * 0.58 +
                brownRaw * targetBrown * 0.65) * masterFade

            val clamped = mixed.coerceIn(-0.95, 0.95)
            buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            sampleIndex++
          }

          track.write(buffer, 0, chunkFrames)
        }
      } catch (_: Throwable) {
        // Safely swallow audio sink errors on devices without active output
      } finally {
        runCatching {
          track.pause()
          track.flush()
          track.release()
        }
        playing = false
      }
    }
  }

  fun stopAmbience() {
    playing = false
    ambienceJob?.cancel()
    ambienceJob = null
  }

  fun playChime() {
    chimeJob?.cancel()
    chimeJob = scope.launch {
      val durationSec = 2.6
      val totalFrames = (sampleRate * durationSec).toInt()
      val samples = ShortArray(totalFrames)

      val f0 = 432.0 // Warm calm fundamental
      val f1 = 864.0
      val f2 = 1296.0
      val f3 = 648.0 // Soft fifth overtone

      for (i in 0 until totalFrames) {
        val t = i.toDouble() / sampleRate
        val attack = (1.0 - exp(-t * 55.0))
        val env0 = exp(-t * 1.65) * attack
        val env1 = exp(-t * 2.55) * attack
        val env2 = exp(-t * 4.10) * attack
        val env3 = exp(-t * 2.95) * attack

        val wave =
          0.56 * sin(2.0 * PI * f0 * t) * env0 +
            0.22 * sin(2.0 * PI * f1 * t) * env1 +
            0.10 * sin(2.0 * PI * f2 * t) * env2 +
            0.12 * sin(2.0 * PI * f3 * t) * env3

        samples[i] = (wave * 0.48 * Short.MAX_VALUE).toInt().coerceIn(
          Short.MIN_VALUE.toInt(),
          Short.MAX_VALUE.toInt(),
        ).toShort()
      }

      val track = runCatching {
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setSampleRate(sampleRate)
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(samples.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      }.getOrNull() ?: return@launch

      try {
        track.write(samples, 0, samples.size)
        track.play()
        kotlinx.coroutines.delay((durationSec * 1000).toLong() + 150L)
      } catch (_: Throwable) {
        // Ignore playback errors safely
      } finally {
        runCatching {
          track.stop()
          track.release()
        }
      }
    }
  }

  fun release() {
    stopAmbience()
    chimeJob?.cancel()
    scope.cancel()
  }
}
