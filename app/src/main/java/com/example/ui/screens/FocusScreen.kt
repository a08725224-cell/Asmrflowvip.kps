package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TimerMode
import com.example.viewmodel.FocusUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusScreen(
  state: FocusUiState,
  isAmbiencePlaying: Boolean,
  onSelectMode: (TimerMode) -> Unit,
  onToggleTimer: () -> Unit,
  onResetTimer: () -> Unit,
  onSkipPhase: () -> Unit,
  onUpdateIntention: (String) -> Unit,
  onToggleAmbience: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showIntentionDialog by remember { mutableStateOf(false) }
  val scrollState = rememberScrollState()

  val accentColor by animateColorAsState(
    targetValue = when (state.mode) {
      TimerMode.FOCUS -> MaterialTheme.colorScheme.primary
      TimerMode.SHORT_BREAK -> MaterialTheme.colorScheme.secondary
      TimerMode.LONG_BREAK -> MaterialTheme.colorScheme.tertiary
    },
    animationSpec = tween(320),
    label = "focus_accent",
  )

  val accentContainer by animateColorAsState(
    targetValue = when (state.mode) {
      TimerMode.FOCUS -> MaterialTheme.colorScheme.primaryContainer
      TimerMode.SHORT_BREAK -> MaterialTheme.colorScheme.secondaryContainer
      TimerMode.LONG_BREAK -> MaterialTheme.colorScheme.tertiaryContainer
    },
    animationSpec = tween(320),
    label = "focus_accent_container",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            MaterialTheme.colorScheme.background,
            accentContainer.copy(alpha = 0.28f),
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
        .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Subtle botanical editorial header card
      FocusHeaderCard(
        subtitle = stringResource(R.string.focus_subtitle),
        mode = state.mode,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Mode selector pills
      ModeSelectorRow(
        selectedMode = state.mode,
        accentColor = accentColor,
        onSelectMode = onSelectMode,
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Session intention chip
      IntentionChip(
        intention = state.intention,
        onClick = { showIntentionDialog = true },
        onClear = { onUpdateIntention("") },
      )

      Spacer(modifier = Modifier.height(22.dp))

      // Sculptural Timer Dial
      FocusTimerDial(
        state = state,
        accentColor = accentColor,
        accentContainer = accentContainer,
        modifier = Modifier
          .fillMaxWidth(0.84f)
          .widthIn(max = 316.dp)
          .aspectRatio(1f),
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Primary tactile controls
      FocusControlsRow(
        isRunning = state.isRunning,
        accentColor = accentColor,
        onToggle = onToggleTimer,
        onReset = onResetTimer,
        onSkip = onSkipPhase,
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Inline Ambient Soundscape Toggle Strip
      AmbientQuickStrip(
        isPlaying = isAmbiencePlaying,
        accentColor = accentColor,
        onToggle = onToggleAmbience,
      )

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showIntentionDialog) {
    IntentionDialog(
      currentText = state.intention,
      onDismiss = { showIntentionDialog = false },
      onSave = { text ->
        onUpdateIntention(text)
        showIntentionDialog = false
      },
    )
  }
}

@Composable
private fun FocusHeaderCard(
  subtitle: String,
  mode: TimerMode,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .height(104.dp),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_focus_banner),
        contentDescription = stringResource(R.string.banner_focus_desc),
        contentScale = ContentScale.Crop,
        alpha = 0.62f,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                Color.Transparent,
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .align(Alignment.CenterStart)
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = when (mode) {
            TimerMode.FOCUS -> subtitle
            TimerMode.SHORT_BREAK -> "Pause, stretch, and rest your eyes"
            TimerMode.LONG_BREAK -> "Step away and recharge fully"
          },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ModeSelectorRow(
  selectedMode: TimerMode,
  accentColor: Color,
  onSelectMode: (TimerMode) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      val items = listOf(
        Triple(TimerMode.FOCUS, R.string.mode_focus, "mode_focus_button"),
        Triple(TimerMode.SHORT_BREAK, R.string.mode_short_break, "mode_short_break_button"),
        Triple(TimerMode.LONG_BREAK, R.string.mode_long_break, "mode_long_break_button"),
      )
      items.forEach { (mode, labelRes, tag) ->
        val isSelected = selectedMode == mode
        val bgColor by animateColorAsState(
          targetValue = if (isSelected) accentColor else Color.Transparent,
          animationSpec = tween(220),
          label = "mode_pill_bg",
        )
        val fgColor by animateColorAsState(
          targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          animationSpec = tween(220),
          label = "mode_pill_fg",
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable { onSelectMode(mode) }
            .testTag(tag)
            .padding(horizontal = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelLarge,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun IntentionChip(
  intention: String,
  onClick: () -> Unit,
  onClear: () -> Unit,
) {
  val hasIntention = intention.isNotBlank()
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = if (hasIntention) {
      MaterialTheme.colorScheme.surface
    } else {
      MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
    },
    border = BorderStroke(
      1.dp,
      if (hasIntention) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier
      .heightIn(min = 48.dp)
      .testTag("intention_chip"),
  ) {
    Row(
      modifier = Modifier.padding(
        start = 16.dp,
        end = if (hasIntention) 4.dp else 16.dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Edit,
        contentDescription = stringResource(R.string.cd_edit_intention),
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = if (hasIntention) intention else stringResource(R.string.focus_intent_placeholder),
        style = MaterialTheme.typography.bodyMedium,
        color = if (hasIntention) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      AnimatedVisibility(
        visible = hasIntention,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        IconButton(
          onClick = onClear,
          modifier = Modifier.testTag("clear_intention_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_clear_intention),
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun FocusTimerDial(
  state: FocusUiState,
  accentColor: Color,
  accentContainer: Color,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = state.progress,
    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
    label = "dial_progress",
  )

  val pulseTransition = rememberInfiniteTransition(label = "dial_pulse")
  val pulseFactor by pulseTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_factor",
  )
  val glowScale = if (state.isRunning) pulseFactor else 0.97f

  val trackColor = MaterialTheme.colorScheme.outlineVariant
  val tickInactiveColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
  val surfaceColor = MaterialTheme.colorScheme.surface

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val outerRadius = size.minDimension / 2f

      // Breathing ambient radial halo
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            accentContainer.copy(alpha = if (state.isRunning) 0.72f else 0.42f),
            accentContainer.copy(alpha = 0f),
          ),
          center = center,
          radius = outerRadius * glowScale,
        ),
        radius = outerRadius * glowScale,
        center = center,
      )

      // Inner soft parchment disc
      val discRadius = outerRadius * 0.79f
      drawCircle(
        color = surfaceColor,
        radius = discRadius,
        center = center,
      )

      // 60 fine dial tick marks
      val tickCount = 60
      for (i in 0 until tickCount) {
        val angleDeg = -90.0 + (i * 360.0 / tickCount)
        val angleRad = angleDeg * (PI / 180.0)
        val isMajor = i % 5 == 0
        val tickStartR = outerRadius * 0.84f
        val tickEndR = outerRadius * if (isMajor) 0.90f else 0.875f
        val passed = (i.toFloat() / tickCount) <= animatedProgress
        drawLine(
          color = if (passed && animatedProgress > 0.005f) accentColor.copy(alpha = 0.85f) else tickInactiveColor,
          start = Offset(
            center.x + (cos(angleRad) * tickStartR).toFloat(),
            center.y + (sin(angleRad) * tickStartR).toFloat(),
          ),
          end = Offset(
            center.x + (cos(angleRad) * tickEndR).toFloat(),
            center.y + (sin(angleRad) * tickEndR).toFloat(),
          ),
          strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Main progress ring track
      val ringRadius = outerRadius * 0.76f
      val ringStroke = 9.dp.toPx()
      drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
        size = Size(ringRadius * 2f, ringRadius * 2f),
        style = Stroke(width = ringStroke, cap = StrokeCap.Round),
      )

      // Active sweep arc
      val sweep = animatedProgress * 360f
      if (sweep > 0.5f) {
        drawArc(
          color = accentColor,
          startAngle = -90f,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
          size = Size(ringRadius * 2f, ringRadius * 2f),
          style = Stroke(width = ringStroke, cap = StrokeCap.Round),
        )
      }

      // Tactile indicator bead at progress head
      val headRad = (-90.0 + sweep) * (PI / 180.0)
      val headPos = Offset(
        center.x + (cos(headRad) * ringRadius).toFloat(),
        center.y + (sin(headRad) * ringRadius).toFloat(),
      )
      drawCircle(
        color = surfaceColor,
        radius = 8.dp.toPx(),
        center = headPos,
      )
      drawCircle(
        color = accentColor,
        radius = 5.dp.toPx(),
        center = headPos,
      )
    }

    // Center typography & round dots
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      val statusLabel = when {
        state.isRunning -> stringResource(R.string.status_running)
        state.isCompleted -> stringResource(R.string.status_complete)
        state.remainingMillis < state.totalMillis -> stringResource(R.string.status_paused)
        else -> stringResource(R.string.status_ready)
      }
      Text(
        text = statusLabel.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = accentColor,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = state.formattedTime,
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("timer_countdown_text"),
      )
      Spacer(modifier = Modifier.height(10.dp))

      // Round progress dots
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val visibleDots = state.totalRounds.coerceAtMost(8)
        for (idx in 1..visibleDots) {
          val filled = idx < state.currentRound || (idx == state.currentRound && state.mode != TimerMode.FOCUS)
          val active = idx == state.currentRound && state.mode == TimerMode.FOCUS
          Box(
            modifier = Modifier
              .size(if (active) 9.dp else 7.dp)
              .clip(CircleShape)
              .background(
                when {
                  filled -> accentColor
                  active -> accentColor.copy(alpha = 0.45f)
                  else -> MaterialTheme.colorScheme.outlineVariant
                }
              )
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.round_label, state.currentRound, state.totalRounds),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FocusControlsRow(
  isRunning: Boolean,
  accentColor: Color,
  onToggle: () -> Unit,
  onReset: () -> Unit,
  onSkip: () -> Unit,
) {
  val playScale by animateFloatAsState(
    targetValue = if (isRunning) 0.96f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "play_scale",
  )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Reset button (56dp tactile circle)
    Surface(
      onClick = onReset,
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier
        .size(56.dp)
        .testTag("reset_timer_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.Replay,
          contentDescription = stringResource(R.string.cd_reset_timer),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    // Play / Pause primary circle
    Surface(
      onClick = onToggle,
      shape = CircleShape,
      color = accentColor,
      shadowElevation = 4.dp,
      modifier = Modifier
        .size(80.dp)
        .scale(playScale)
        .testTag("play_pause_timer_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.cd_play_pause_timer),
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(36.dp),
        )
      }
    }

    // Skip phase button (56dp tactile circle)
    Surface(
      onClick = onSkip,
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier
        .size(56.dp)
        .testTag("skip_phase_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.SkipNext,
          contentDescription = stringResource(R.string.cd_skip_phase),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
private fun AmbientQuickStrip(
  isPlaying: Boolean,
  accentColor: Color,
  onToggle: () -> Unit,
) {
  Surface(
    onClick = onToggle,
    shape = MaterialTheme.shapes.medium,
    color = if (isPlaying) {
      accentColor.copy(alpha = 0.12f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      1.dp,
      if (isPlaying) accentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .testTag("ambient_quick_toggle"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(
            if (isPlaying) accentColor else MaterialTheme.colorScheme.surfaceContainerHigh
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeOff,
          contentDescription = stringResource(R.string.cd_toggle_audio),
          tint = if (isPlaying) {
            MaterialTheme.colorScheme.onPrimary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.ambient_strip_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(
            if (isPlaying) R.string.ambient_strip_playing else R.string.ambient_strip_muted
          ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = if (isPlaying) "ON" else "OFF",
        style = MaterialTheme.typography.labelSmall,
        color = if (isPlaying) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun IntentionDialog(
  currentText: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var draft by remember(currentText) { mutableStateOf(currentText) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.focus_intent_dialog_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      OutlinedTextField(
        value = draft,
        onValueChange = { if (it.length <= 60) draft = it },
        placeholder = { Text(stringResource(R.string.focus_intent_dialog_hint)) },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("intention_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = { onSave(draft) },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("save_intention_button"),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}
