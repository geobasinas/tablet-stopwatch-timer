package com.chronotab.app

import android.app.Application
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chronotab.app.data.AccentPalette
import com.chronotab.app.data.AppSettings
import com.chronotab.app.data.SettingsRepository
import com.chronotab.app.data.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NavTab(val label: String) {
    STOPWATCH("Stopwatch"),
    TIMER("Timer"),
    SETTINGS("Settings")
}

data class LapRecord(
    val number: Int,
    val lapMillis: Long,
    val totalMillis: Long
)

data class StopwatchUiState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<LapRecord> = emptyList()
)

enum class TimerPhase {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

data class TimerUiState(
    val pickedHours: Int = 0,
    val pickedMinutes: Int = 5,
    val pickedSeconds: Int = 0,
    val pickerRevision: Int = 0,
    val totalMillis: Long = 0L,
    val remainingMillis: Long = 0L,
    val phase: TimerPhase = TimerPhase.IDLE
) {
    val pickedTotalMillis: Long
        get() = ((pickedHours * 3600L) + (pickedMinutes * 60L) + pickedSeconds) * 1000L
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepo = SettingsRepository(application)

    private val _selectedTab = MutableStateFlow(NavTab.STOPWATCH)
    val selectedTab: StateFlow<NavTab> = _selectedTab.asStateFlow()

    private val _settings = MutableStateFlow(settingsRepo.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchUiState())
    val stopwatch: StateFlow<StopwatchUiState> = _stopwatch.asStateFlow()

    private val _timer = MutableStateFlow(TimerUiState())
    val timer: StateFlow<TimerUiState> = _timer.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartRealtime: Long = 0L
    private var stopwatchAccumulated: Long = 0L
    private var lastLapTotalMillis: Long = 0L

    private var timerJob: Job? = null
    private var timerEndRealtime: Long = 0L
    private var activeRingtone: Ringtone? = null

    fun selectTab(tab: NavTab) {
        _selectedTab.value = tab
    }

    // --- Stopwatch ---

    fun toggleStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning) {
            pauseStopwatch()
        } else {
            startStopwatch()
        }
    }

    private fun startStopwatch() {
        stopwatchStartRealtime = SystemClock.elapsedRealtime()
        _stopwatch.update { it.copy(isRunning = true) }
        stopwatchJob?.cancel()
        stopwatchJob = viewModelScope.launch {
            while (true) {
                val now = SystemClock.elapsedRealtime()
                val elapsed = stopwatchAccumulated + (now - stopwatchStartRealtime)
                _stopwatch.update { it.copy(elapsedMillis = elapsed) }
                delay(33L)
            }
        }
    }

    private fun pauseStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        val now = SystemClock.elapsedRealtime()
        stopwatchAccumulated += (now - stopwatchStartRealtime)
        _stopwatch.update { it.copy(elapsedMillis = stopwatchAccumulated, isRunning = false) }
    }

    fun recordLap() {
        val current = _stopwatch.value
        if (current.elapsedMillis <= 0L) return
        val total = current.elapsedMillis
        val lapDuration = (total - lastLapTotalMillis).coerceAtLeast(0L)
        lastLapTotalMillis = total
        val nextNumber = current.laps.size + 1
        _stopwatch.update {
            it.copy(laps = listOf(LapRecord(nextNumber, lapDuration, total)) + it.laps)
        }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        stopwatchAccumulated = 0L
        lastLapTotalMillis = 0L
        _stopwatch.value = StopwatchUiState()
    }

    // --- Timer ---

    fun setPickedHours(hours: Int) {
        val normalized = ((hours % 100) + 100) % 100
        _timer.update { it.copy(pickedHours = normalized) }
    }

    fun setPickedMinutes(minutes: Int) {
        val normalized = ((minutes % 60) + 60) % 60
        _timer.update { it.copy(pickedMinutes = normalized) }
    }

    fun setPickedSeconds(seconds: Int) {
        val normalized = ((seconds % 60) + 60) % 60
        _timer.update { it.copy(pickedSeconds = normalized) }
    }

    fun applyTimerPreset(hours: Int, minutes: Int, seconds: Int) {
        _timer.update {
            it.copy(
                pickedHours = hours.coerceIn(0, 99),
                pickedMinutes = minutes.coerceIn(0, 59),
                pickedSeconds = seconds.coerceIn(0, 59),
                pickerRevision = it.pickerRevision + 1
            )
        }
    }

    fun startTimer() {
        stopAlarm()
        val current = _timer.value
        val duration = when (current.phase) {
            TimerPhase.PAUSED -> current.remainingMillis
            else -> current.pickedTotalMillis
        }
        if (duration <= 0L) return

        val total = if (current.phase == TimerPhase.PAUSED) current.totalMillis else duration
        timerEndRealtime = SystemClock.elapsedRealtime() + duration
        _timer.update {
            it.copy(
                totalMillis = total,
                remainingMillis = duration,
                phase = TimerPhase.RUNNING
            )
        }
        launchTimerLoop()
    }

    private fun launchTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = (timerEndRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                if (remaining <= 0L) {
                    _timer.update { it.copy(remainingMillis = 0L, phase = TimerPhase.FINISHED) }
                    triggerAlarm()
                    break
                } else {
                    _timer.update { it.copy(remainingMillis = remaining) }
                }
                delay(50L)
            }
        }
    }

    fun pauseTimer() {
        if (_timer.value.phase != TimerPhase.RUNNING) return
        timerJob?.cancel()
        timerJob = null
        val remaining = (timerEndRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _timer.update { it.copy(remainingMillis = remaining, phase = TimerPhase.PAUSED) }
    }

    fun addOneMinuteToTimer() {
        val current = _timer.value
        if (current.phase != TimerPhase.RUNNING && current.phase != TimerPhase.PAUSED) return
        val extra = 60_000L
        if (current.phase == TimerPhase.RUNNING) {
            timerEndRealtime += extra
        }
        _timer.update {
            it.copy(
                totalMillis = it.totalMillis + extra,
                remainingMillis = it.remainingMillis + extra
            )
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        stopAlarm()
        _timer.update {
            it.copy(
                totalMillis = 0L,
                remainingMillis = 0L,
                phase = TimerPhase.IDLE
            )
        }
    }

    fun restartTimer() {
        stopAlarm()
        val duration = _timer.value.pickedTotalMillis
        if (duration <= 0L) {
            resetTimer()
            return
        }
        timerEndRealtime = SystemClock.elapsedRealtime() + duration
        _timer.update {
            it.copy(
                totalMillis = duration,
                remainingMillis = duration,
                phase = TimerPhase.RUNNING
            )
        }
        launchTimerLoop()
    }

    private fun triggerAlarm() {
        val ctx = getApplication<Application>()
        if (_settings.value.timerSoundEnabled) {
            runCatching {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                val ringtone = RingtoneManager.getRingtone(ctx, uri)
                ringtone?.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone?.isLooping = true
                }
                ringtone?.play()
                activeRingtone = ringtone
            }
        }
        if (_settings.value.hapticFeedbackEnabled) {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = ctx.getSystemService(VibratorManager::class.java)
                    vm?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    ctx.getSystemService(Vibrator::class.java)
                }
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 350, 200, 350, 200, 350), -1)
                )
            }
        }
    }

    fun stopAlarm() {
        runCatching { activeRingtone?.stop() }
        activeRingtone = null
    }

    // --- Settings ---

    fun updateThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun updateAmoledBlack(enabled: Boolean) = updateSettings { it.copy(amoledBlack = enabled) }
    fun updateAccentPalette(palette: AccentPalette) = updateSettings { it.copy(accentPalette = palette) }
    fun updateKeepScreenOn(enabled: Boolean) = updateSettings { it.copy(keepScreenOn = enabled) }
    fun updateTimerSound(enabled: Boolean) = updateSettings { it.copy(timerSoundEnabled = enabled) }
    fun updateHapticFeedback(enabled: Boolean) = updateSettings { it.copy(hapticFeedbackEnabled = enabled) }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        settingsRepo.save(next)
    }

    override fun onCleared() {
        super.onCleared()
        stopAlarm()
    }
}
