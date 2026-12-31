package com.chronotab.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chronotab.app.ui.components.FloatingBottomBar
import com.chronotab.app.ui.screens.SettingsScreen
import com.chronotab.app.ui.screens.StopwatchScreen
import com.chronotab.app.ui.screens.TimerScreen
import com.chronotab.app.ui.theme.ChronoTabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()

            DisposableEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose { }
            }

            ChronoTabTheme(settings = settings) {
                ChronoTabApp(vm = vm)
            }
        }
    }
}

@Composable
private fun ChronoTabApp(vm: MainViewModel) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val stopwatch by vm.stopwatch.collectAsStateWithLifecycle()
    val timer by vm.timer.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            val isTablet = maxWidth >= 600.dp

            Box(modifier = Modifier.fillMaxSize()) {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(220),
                    label = "tabCrossfade",
                    modifier = Modifier.fillMaxSize()
                ) { tab ->
                    when (tab) {
                        NavTab.STOPWATCH -> StopwatchScreen(
                            state = stopwatch,
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                            onToggle = vm::toggleStopwatch,
                            onLap = vm::recordLap,
                            onReset = vm::resetStopwatch
                        )
                        NavTab.TIMER -> TimerScreen(
                            state = timer,
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                            onHoursChange = vm::setPickedHours,
                            onMinutesChange = vm::setPickedMinutes,
                            onSecondsChange = vm::setPickedSeconds,
                            onApplyPreset = vm::applyTimerPreset,
                            onStart = vm::startTimer,
                            onPause = vm::pauseTimer,
                            onAddOneMinute = vm::addOneMinuteToTimer,
                            onReset = vm::resetTimer,
                            onRestart = vm::restartTimer
                        )
                        NavTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onThemeModeChange = vm::updateThemeMode,
                            onAmoledBlackChange = vm::updateAmoledBlack,
                            onAccentPaletteChange = vm::updateAccentPalette,
                            onKeepScreenOnChange = vm::updateKeepScreenOn,
                            onTimerSoundChange = vm::updateTimerSound,
                            onHapticFeedbackChange = vm::updateHapticFeedback
                        )
                    }
                }

                FloatingBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = vm::selectTab,
                    isTablet = isTablet,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
