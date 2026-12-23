package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BreathPhase
import com.example.model.BreathPreset
import com.example.model.BreathPresets
import com.example.viewmodel.BreatheUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BreatheScreen(
  state: BreatheUiState,
  onSelectPreset: (String) -> Unit,
  onSelectCycles: (Int) -> Unit,
  onToggleBreathe: () -> Unit,
  onResetBreathe: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val accentColor by animateColorAsState(
    targetValue = when (state.phase) {
      BreathPhase.INHALE -> MaterialTheme.colorScheme.primary
      BreathPhase.HOLD -> MaterialTheme.colorScheme.secondary
      BreathPhase.EXHALE -> MaterialTheme.colorScheme.tertiary
      BreathPhase.REST -> MaterialTheme.colorScheme.tertiary
      BreathPhase.COMPLETE -> MaterialTheme.colorScheme.primary
      BreathPhase.READY -> MaterialTheme.colorScheme.tertiary
    },
    animationSpec = tween(600),
    label = "breath_accent",
  )

  val containerTint by animateColorAsState(
    targetValue = when (state.phase) {
      BreathPhase.INHALE -> MaterialTheme.colorScheme.primaryContainer
      BreathPhase.HOLD -> MaterialTheme.colorScheme.secondaryContainer
      BreathPhase.EXHALE, BreathPhase.REST, BreathPhase.READY -> MaterialTheme.colorScheme.tertiaryContainer
      BreathPhase.COMPLETE -> MaterialTheme.colorScheme.primaryContainer
    },
    animationSpec = tween(600),
    label = "breath_container_tint",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            MaterialTheme.colorScheme.background,
            containerTint.copy(alpha = 0.34f),
            MaterialTheme.colorScheme.background,
          )
        )
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .verticalScroll(scrollState)
        .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
      ) {
        Text(
          text = stringResource(R.string.breathe_title),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.breathe_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Preset grid (2x2)
      BreathPresetGrid(
        selectedPresetId = state.preset.id,
        onSelectPreset = onSelectPreset,
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Animated organic breathing lotus orb
      BreathingOrbCanvas(
        state = state,
        accentColor = accentColor,
        containerColor = containerTint,
        modifier = Modifier
          .fillMaxWidth(0.84f)
          .widthIn(max = 296.dp)
          .aspectRatio(1f),
      )

      Spacer(modifier = Modifier.height(10.dp))

      AnimatedVisibility(
        visible = state.phase == BreathPhase.COMPLETE,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Text(
          text = stringResource(R.string.breathe_complete_message),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(bottom = 8.dp),
        )
      }

      Text(
        text = stringResource(R.string.breathe_rounds_progress, state.currentCycle, state.targetCycles),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Breathe Controls
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Surface(
          onClick = onResetBreathe,
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .size(56.dp)
            .testTag("reset_breathe_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Replay,
              contentDescription = stringResource(R.string.cd_reset_breathe),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Surface(
          onClick = onToggleBreathe,
          shape = CircleShape,
          color = accentColor,
          shadowElevation = 4.dp,
          modifier = Modifier
            .size(78.dp)
            .testTag("play_pause_breathe_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = stringResource(R.string.cd_play_pause_breathe),
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(36.dp),
            )
          }
        }

        // Balance spacer so primary button stays visually centered
        Spacer(modifier = Modifier.size(56.dp))
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Cycle target selector
      CycleSelectorRow(
        selectedCycles = state.targetCycles,
        accentColor = accentColor,
        onSelectCycles = onSelectCycles,
      )

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun BreathPresetGrid(
  selectedPresetId: String,
  onSelectPreset: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    BreathPresets.chunked(2).forEach { rowPresets ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowPresets.forEach { preset ->
          BreathPresetCard(
            preset = preset,
            selected = preset.id == selectedPresetId,
            onClick = { onSelectPreset(preset.id) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun BreathPresetCard(
  preset: BreathPreset,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.surface
    } else {
      MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f)
    },
    animationSpec = tween(200),
    label = "preset_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.tertiary
    } else {
      MaterialTheme.colorScheme.outlineVariant
    },
    animationSpec = tween(200),
    label = "preset_border",
  )

  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = bgColor,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    modifier = modifier
      .heightIn(min = 78.dp)
      .testTag("breath_preset_${preset.id}"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(preset.titleRes),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(preset.patternRes),
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) {
            MaterialTheme.colorScheme.tertiary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        )
      }
      Text(
        text = stringResource(preset.descRes),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun BreathingOrbCanvas(
  state: BreatheUiState,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
) {
  val spinTransition = rememberInfiniteTransition(label = "orb_spin")
  val rotationDeg by spinTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 28_000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "orb_rotation",
  )

  val expansion = state.orbExpansion
  val innerSurface = MaterialTheme.colorScheme.surface

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val maxR = size.minDimension / 2f

      // Subtle outer boundary guide
      drawCircle(
        color = containerColor.copy(alpha = 0.55f),
        radius = maxR * 0.94f,
        center = center,
      )

      // 6 overlapping translucent lotus petals rotating slowly
      val petalCount = 6
      val petalRadius = maxR * (0.30f + 0.22f * expansion)
      val petalOffset = maxR * (0.10f + 0.24f * expansion)

      rotate(degrees = if (state.isRunning) rotationDeg else 15f, pivot = center) {
        for (i in 0 until petalCount) {
          val rad = (i * 360.0 / petalCount) * (PI / 180.0)
          val px = center.x + (cos(rad) * petalOffset).toFloat()
          val py = center.y + (sin(rad) * petalOffset).toFloat()
          drawCircle(
            color = accentColor.copy(alpha = 0.14f + 0.08f * expansion),
            radius = petalRadius,
            center = Offset(px, py),
          )
        }
      }

      // Soft concentric aura
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            accentColor.copy(alpha = 0.34f),
            accentColor.copy(alpha = 0.06f),
          ),
          center = center,
          radius = maxR * (0.42f + 0.34f * expansion),
        ),
        radius = maxR * (0.42f + 0.34f * expansion),
        center = center,
      )

      // Crisp calm core circle
      drawCircle(
        color = innerSurface.copy(alpha = 0.94f),
        radius = maxR * (0.32f + 0.11f * expansion),
        center = center,
      )
      drawCircle(
        color = accentColor.copy(alpha = 0.38f),
        radius = maxR * (0.32f + 0.11f * expansion),
        center = center,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      val labelRes = when (state.phase) {
        BreathPhase.READY -> R.string.phase_ready
        BreathPhase.INHALE -> R.string.phase_inhale
        BreathPhase.HOLD -> R.string.phase_hold
        BreathPhase.EXHALE -> R.string.phase_exhale
        BreathPhase.REST -> R.string.phase_rest
        BreathPhase.COMPLETE -> R.string.status_complete
      }
      Text(
        text = stringResource(labelRes),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("breath_phase_label"),
      )
      if (state.secondsRemainingInPhase > 0 && state.phase != BreathPhase.READY) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${state.secondsRemainingInPhase}s",
          style = MaterialTheme.typography.labelLarge,
          color = accentColor,
        )
      }
    }
  }
}

@Composable
private fun CycleSelectorRow(
  selectedCycles: Int,
  accentColor: Color,
  onSelectCycles: (Int) -> Unit,
) {
  val options = listOf(3, 5, 8, 12)
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.breathe_target_label),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { count ->
          val active = selectedCycles == count
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(
                if (active) accentColor else MaterialTheme.colorScheme.surfaceContainer
              )
              .clickable { onSelectCycles(count) }
              .testTag("cycle_option_$count"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = count.toString(),
              style = MaterialTheme.typography.labelLarge,
              color = if (active) {
                MaterialTheme.colorScheme.onPrimary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }
        }
      }
    }
  }
}
