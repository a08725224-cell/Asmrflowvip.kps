package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ThemePreference
import com.example.ui.screens.BreatheScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.CadenceTheme
import com.example.viewmodel.CadenceViewModel
import com.example.viewmodel.HapticCue

const val ROUTE_FOCUS = "focus"
const val ROUTE_BREATHE = "breathe"
const val ROUTE_STUDIO = "studio"

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopLevelDestinations = listOf(
  NavDestination(
    route = ROUTE_FOCUS,
    labelRes = R.string.nav_focus,
    selectedIcon = Icons.Rounded.Timer,
    unselectedIcon = Icons.Outlined.Timer,
    testTag = "nav_focus_item",
  ),
  NavDestination(
    route = ROUTE_BREATHE,
    labelRes = R.string.nav_breathe,
    selectedIcon = Icons.Rounded.Air,
    unselectedIcon = Icons.Outlined.Air,
    testTag = "nav_breathe_item",
  ),
  NavDestination(
    route = ROUTE_STUDIO,
    labelRes = R.string.nav_studio,
    selectedIcon = Icons.Rounded.Tune,
    unselectedIcon = Icons.Outlined.Tune,
    testTag = "nav_studio_item",
  ),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CadenceApp()
    }
  }
}

@Composable
private fun CadenceApp(viewModel: CadenceViewModel = viewModel()) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val focusState by viewModel.focusState.collectAsStateWithLifecycle()
  val breatheState by viewModel.breatheState.collectAsStateWithLifecycle()
  val sessionTotals by viewModel.sessionTotals.collectAsStateWithLifecycle()
  val isAmbiencePlaying by viewModel.isAmbiencePlaying.collectAsStateWithLifecycle()

  val useDarkTheme = when (preferences.themePreference) {
    ThemePreference.SYSTEM -> isSystemInDarkTheme()
    ThemePreference.LIGHT -> false
    ThemePreference.DARK -> true
  }

  // Trigger real haptics on timer/breathing transitions
  val haptics = LocalHapticFeedback.current
  LaunchedEffect(viewModel) {
    viewModel.hapticCue.collect { cue ->
      when (cue) {
        HapticCue.SoftTick -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        HapticCue.PhaseShift -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        HapticCue.Complete -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
  }

  // Match status/nav bar icon polarity to current theme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !useDarkTheme
      controller.isAppearanceLightNavigationBars = !useDarkTheme
    }
  }

  CadenceTheme(darkTheme = useDarkTheme) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_FOCUS

    val navigateTo: (String) -> Unit = { route ->
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
          saveState = true
        }
        launchSingleTop = true
        restoreState = true
      }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 600.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 0.dp,
            ) {
              TopLevelDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTo(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(dest.labelRes),
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              Spacer(modifier = Modifier.weight(1f))
              TopLevelDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTo(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(dest.labelRes),
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
              Spacer(modifier = Modifier.weight(1f))
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            NavHost(
              navController = navController,
              startDestination = ROUTE_FOCUS,
              enterTransition = { fadeIn(tween(180)) as EnterTransition },
              exitTransition = { fadeOut(tween(140)) as ExitTransition },
            ) {
              composable(ROUTE_FOCUS) {
                FocusScreen(
                  state = focusState,
                  isAmbiencePlaying = isAmbiencePlaying,
                  onSelectMode = viewModel::selectTimerMode,
                  onToggleTimer = viewModel::toggleFocusTimer,
                  onResetTimer = viewModel::resetFocusTimer,
                  onSkipPhase = viewModel::skipFocusPhase,
                  onUpdateIntention = viewModel::updateIntention,
                  onToggleAmbience = viewModel::toggleAmbience,
                )
              }
              composable(ROUTE_BREATHE) {
                BreatheScreen(
                  state = breatheState,
                  onSelectPreset = viewModel::selectBreathPreset,
                  onSelectCycles = viewModel::setTargetBreathCycles,
                  onToggleBreathe = viewModel::toggleBreathe,
                  onResetBreathe = viewModel::resetBreathe,
                )
              }
              composable(ROUTE_STUDIO) {
                StudioScreen(
                  preferences = preferences,
                  sessionTotals = sessionTotals,
                  isAmbiencePlaying = isAmbiencePlaying,
                  onToggleAmbience = viewModel::toggleAmbience,
                  onRainChange = viewModel::setRainVolume,
                  onWindChange = viewModel::setWindVolume,
                  onBrownChange = viewModel::setBrownVolume,
                  onFocusMinutesChange = viewModel::updateFocusMinutes,
                  onShortBreakChange = viewModel::updateShortBreakMinutes,
                  onLongBreakChange = viewModel::updateLongBreakMinutes,
                  onRoundsChange = viewModel::updateRoundsBeforeLongBreak,
                  onAutoStartChange = viewModel::updateAutoStartNext,
                  onChimeChange = viewModel::updateChimeEnabled,
                  onHapticsChange = viewModel::updateHapticsEnabled,
                  onTestChime = viewModel::testChime,
                  onThemeChange = viewModel::updateThemePreference,
                  onResetSessionTotals = viewModel::resetSessionTotals,
                )
              }
            }
          }
        }
      }
    }
  }
}
