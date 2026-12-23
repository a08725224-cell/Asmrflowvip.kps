package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CadencePreferences
import com.example.model.SessionTotals
import com.example.model.ThemePreference
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
  preferences: CadencePreferences,
  sessionTotals: SessionTotals,
  isAmbiencePlaying: Boolean,
  onToggleAmbience: () -> Unit,
  onRainChange: (Float) -> Unit,
  onWindChange: (Float) -> Unit,
  onBrownChange: (Float) -> Unit,
  onFocusMinutesChange: (Int) -> Unit,
  onShortBreakChange: (Int) -> Unit,
  onLongBreakChange: (Int) -> Unit,
  onRoundsChange: (Int) -> Unit,
  onAutoStartChange: (Boolean) -> Unit,
  onChimeChange: (Boolean) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onTestChime: () -> Unit,
  onThemeChange: (ThemePreference) -> Unit,
  onResetSessionTotals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .verticalScroll(scrollState)
        .padding(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Column {
        Text(
          text = stringResource(R.string.studio_title),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.studio_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Alpine Lake Hero Card with Live Soundscape Toggle
      StudioHeroBanner(
        isPlaying = isAmbiencePlaying,
        onToggle = onToggleAmbience,
      )

      // Soundscape Mixer Card
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.mixer_section_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
              imageVector = Icons.Rounded.GraphicEq,
              contentDescription = null,
              tint = if (isAmbiencePlaying) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              modifier = Modifier.size(20.dp),
            )
          }

          SoundSliderRow(
            icon = Icons.Rounded.WaterDrop,
            label = stringResource(R.string.sound_rain),
            subtitle = stringResource(R.string.sound_rain_desc),
            value = preferences.rainVolume,
            accentColor = MaterialTheme.colorScheme.tertiary,
            testTag = "slider_rain",
            onValueChange = onRainChange,
          )

          SoundSliderRow(
            icon = Icons.Rounded.Air,
            label = stringResource(R.string.sound_wind),
            subtitle = stringResource(R.string.sound_wind_desc),
            value = preferences.windVolume,
            accentColor = MaterialTheme.colorScheme.primary,
            testTag = "slider_wind",
            onValueChange = onWindChange,
          )

          SoundSliderRow(
            icon = Icons.Rounded.Waves,
            label = stringResource(R.string.sound_brown),
            subtitle = stringResource(R.string.sound_brown_desc),
            value = preferences.brownVolume,
            accentColor = MaterialTheme.colorScheme.secondary,
            testTag = "slider_brown",
            onValueChange = onBrownChange,
          )
        }
      }

      // Live Session Summary Card
      SessionSummaryCard(
        totals = sessionTotals,
        onReset = onResetSessionTotals,
      )

      // Timer Rhythm Preferences Card
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.timer_prefs_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))

          StepperRow(
            label = stringResource(R.string.pref_focus_minutes),
            valueText = stringResource(R.string.pref_minutes_format, preferences.focusMinutes),
            canDecrease = preferences.focusMinutes > 5,
            canIncrease = preferences.focusMinutes < 90,
            onDecrease = { onFocusMinutesChange((preferences.focusMinutes - 5).coerceAtLeast(5)) },
            onIncrease = { onFocusMinutesChange((preferences.focusMinutes + 5).coerceAtMost(90)) },
            tagPrefix = "pref_focus",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          StepperRow(
            label = stringResource(R.string.pref_short_break),
            valueText = stringResource(R.string.pref_minutes_format, preferences.shortBreakMinutes),
            canDecrease = preferences.shortBreakMinutes > 1,
            canIncrease = preferences.shortBreakMinutes < 30,
            onDecrease = { onShortBreakChange((preferences.shortBreakMinutes - 1).coerceAtLeast(1)) },
            onIncrease = { onShortBreakChange((preferences.shortBreakMinutes + 1).coerceAtMost(30)) },
            tagPrefix = "pref_short_break",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          StepperRow(
            label = stringResource(R.string.pref_long_break),
            valueText = stringResource(R.string.pref_minutes_format, preferences.longBreakMinutes),
            canDecrease = preferences.longBreakMinutes > 5,
            canIncrease = preferences.longBreakMinutes < 60,
            onDecrease = { onLongBreakChange((preferences.longBreakMinutes - 5).coerceAtLeast(5)) },
            onIncrease = { onLongBreakChange((preferences.longBreakMinutes + 5).coerceAtMost(60)) },
            tagPrefix = "pref_long_break",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          StepperRow(
            label = stringResource(R.string.pref_rounds_before_long),
            valueText = stringResource(R.string.pref_rounds_format, preferences.roundsBeforeLongBreak),
            canDecrease = preferences.roundsBeforeLongBreak > 2,
            canIncrease = preferences.roundsBeforeLongBreak < 8,
            onDecrease = { onRoundsChange((preferences.roundsBeforeLongBreak - 1).coerceAtLeast(2)) },
            onIncrease = { onRoundsChange((preferences.roundsBeforeLongBreak + 1).coerceAtMost(8)) },
            tagPrefix = "pref_rounds",
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          TogglePrefRow(
            label = stringResource(R.string.pref_auto_start),
            checked = preferences.autoStartNext,
            onCheckedChange = onAutoStartChange,
            testTag = "toggle_auto_start",
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.pref_chime),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            TextButton(
              onClick = onTestChime,
              modifier = Modifier.testTag("test_chime_button"),
            ) {
              Text(stringResource(R.string.test_chime_button))
            }
            Switch(
              checked = preferences.chimeEnabled,
              onCheckedChange = onChimeChange,
              modifier = Modifier.testTag("toggle_chime"),
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Vibration,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.pref_haptics),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = preferences.hapticsEnabled,
              onCheckedChange = onHapticsChange,
              modifier = Modifier.testTag("toggle_haptics"),
            )
          }
        }
      }

      // Appearance Selector Card
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.appearance_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(
                Triple(ThemePreference.SYSTEM, R.string.theme_system, "theme_system"),
                Triple(ThemePreference.LIGHT, R.string.theme_light, "theme_light"),
                Triple(ThemePreference.DARK, R.string.theme_dark, "theme_dark"),
              ).forEach { (theme, labelRes, tag) ->
                val selected = preferences.themePreference == theme
                val bg by animateColorAsState(
                  targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                  animationSpec = tween(200),
                  label = "theme_bg",
                )
                val fg by animateColorAsState(
                  targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                  animationSpec = tween(200),
                  label = "theme_fg",
                )
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable { onThemeChange(theme) }
                    .testTag(tag),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun StudioHeroBanner(
  isPlaying: Boolean,
  onToggle: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    modifier = Modifier
      .fillMaxWidth()
      .height(152.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_studio_banner),
        contentDescription = stringResource(R.string.banner_studio_desc),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Black.copy(alpha = 0.08f),
                Color.Black.copy(alpha = 0.52f),
              )
            )
          )
      )
      Row(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.ambient_strip_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Text(
            text = if (isPlaying) "Synthesizing live audio" else "Mix rain, wind & deep hum",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.88f),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(
          onClick = onToggle,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isPlaying) {
              MaterialTheme.colorScheme.secondary
            } else {
              MaterialTheme.colorScheme.primary
            },
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("studio_preview_button"),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(
              if (isPlaying) R.string.mixer_preview_stop else R.string.mixer_preview_play
            ),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun SoundSliderRow(
  icon: ImageVector,
  label: String,
  subtitle: String,
  value: Float,
  accentColor: Color,
  testTag: String,
  onValueChange: (Float) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "${(value * 100).roundToInt()}%",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      colors = SliderDefaults.colors(
        thumbColor = accentColor,
        activeTrackColor = accentColor,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag(testTag),
    )
  }
}

@Composable
private fun SessionSummaryCard(
  totals: SessionTotals,
  onReset: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.session_summary_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.session_summary_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (!totals.isEmpty) {
          TextButton(
            onClick = onReset,
            modifier = Modifier.testTag("reset_session_totals_button"),
          ) {
            Text(stringResource(R.string.session_reset_button))
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatWell(
          value = totals.focusMinutesDisplay.toString(),
          label = stringResource(R.string.metric_focus_min),
          accent = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        StatWell(
          value = totals.blocksCompleted.toString(),
          label = stringResource(R.string.metric_blocks_done),
          accent = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
        )
        StatWell(
          value = totals.breathCyclesCompleted.toString(),
          label = stringResource(R.string.metric_breaths_done),
          accent = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.weight(1f),
        )
      }

      if (totals.isEmpty) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.SelfImprovement,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.session_empty_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun StatWell(
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(MaterialTheme.shapes.medium)
      .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f))
      .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineMedium,
      color = accent,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun StepperRow(
  label: String,
  valueText: String,
  canDecrease: Boolean,
  canIncrease: Boolean,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  tagPrefix: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 52.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    IconButton(
      onClick = onDecrease,
      enabled = canDecrease,
      modifier = Modifier.testTag("${tagPrefix}_dec"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Remove,
        contentDescription = stringResource(R.string.cd_decrease),
        modifier = Modifier.size(20.dp),
      )
    }
    Text(
      text = valueText,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.widthIn(min = 54.dp),
      textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
    IconButton(
      onClick = onIncrease,
      enabled = canIncrease,
      modifier = Modifier.testTag("${tagPrefix}_inc"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(R.string.cd_increase),
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun TogglePrefRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
