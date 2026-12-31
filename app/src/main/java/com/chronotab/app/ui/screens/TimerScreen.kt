package com.chronotab.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronotab.app.TimerPhase
import com.chronotab.app.TimerUiState
import com.chronotab.app.ui.components.InfiniteWheelPicker

@Composable
fun TimerScreen(
    state: TimerUiState,
    hapticsEnabled: Boolean,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onSecondsChange: (Int) -> Unit,
    onClearPicked: () -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onAddOneMinute: () -> Unit,
    onReset: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val isTablet = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 760.dp

        AnimatedContent(
            targetState = state.phase == TimerPhase.IDLE,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "timerMode"
        ) { isIdle ->
            if (isIdle) {
                TimerPickerContent(
                    state = state,
                    isTablet = isTablet,
                    isCompactHeight = isCompactHeight,
                    maxWidthDp = maxWidth,
                    hapticsEnabled = hapticsEnabled,
                    onHoursChange = onHoursChange,
                    onMinutesChange = onMinutesChange,
                    onSecondsChange = onSecondsChange,
                    onClearPicked = onClearPicked,
                    onStart = onStart
                )
            } else {
                TimerCountdownContent(
                    state = state,
                    isTablet = isTablet,
                    maxWidthDp = maxWidth,
                    hapticsEnabled = hapticsEnabled,
                    onStart = onStart,
                    onPause = onPause,
                    onAddOneMinute = onAddOneMinute,
                    onReset = onReset,
                    onRestart = onRestart
                )
            }
        }
    }
}

@Composable
private fun TimerPickerContent(
    state: TimerUiState,
    isTablet: Boolean,
    isCompactHeight: Boolean,
    maxWidthDp: androidx.compose.ui.unit.Dp,
    hapticsEnabled: Boolean,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onSecondsChange: (Int) -> Unit,
    onClearPicked: () -> Unit,
    onStart: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val itemHeight = when {
        isTablet && !isCompactHeight -> 114.dp
        isTablet -> 92.dp
        else -> 76.dp
    }
    val wheelFontSize = when {
        maxWidthDp >= 900.dp && !isCompactHeight -> 104.sp
        maxWidthDp >= 600.dp && !isCompactHeight -> 88.sp
        maxWidthDp >= 600.dp -> 74.sp
        else -> 54.sp
    }
    val wheelWidth = when {
        maxWidthDp >= 900.dp -> 210.dp
        maxWidthDp >= 600.dp -> 170.dp
        else -> 98.dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (isTablet) 36.dp else 16.dp,
                end = if (isTablet) 36.dp else 16.dp,
                top = 20.dp,
                bottom = if (isTablet) 132.dp else 108.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Clean Infinite HH : MM : SS Drag Wheel Card (no tag above, no colored selection band)
        Surface(
            shape = RoundedCornerShape(if (isTablet) 40.dp else 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 2.dp,
            modifier = Modifier.widthIn(max = 960.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(
                    horizontal = if (isTablet) 42.dp else 16.dp,
                    vertical = if (isTablet && !isCompactHeight) 28.dp else 18.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    WheelHeader("HOURS", wheelWidth, isTablet)
                    Spacer(modifier = Modifier.width(if (isTablet) 34.dp else 18.dp))
                    WheelHeader("MINUTES", wheelWidth, isTablet)
                    Spacer(modifier = Modifier.width(if (isTablet) 34.dp else 18.dp))
                    WheelHeader("SECONDS", wheelWidth, isTablet)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    InfiniteWheelPicker(
                        itemCount = 100,
                        value = state.pickedHours,
                        revision = state.pickerRevision,
                        onValueChange = onHoursChange,
                        itemHeight = itemHeight,
                        fontSize = wheelFontSize,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.width(wheelWidth)
                    )

                    Text(
                        text = ":",
                        style = TextStyle(
                            fontSize = wheelFontSize * 0.78f,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = if (isTablet) 8.dp else 2.dp)
                    )

                    InfiniteWheelPicker(
                        itemCount = 60,
                        value = state.pickedMinutes,
                        revision = state.pickerRevision,
                        onValueChange = onMinutesChange,
                        itemHeight = itemHeight,
                        fontSize = wheelFontSize,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.width(wheelWidth)
                    )

                    Text(
                        text = ":",
                        style = TextStyle(
                            fontSize = wheelFontSize * 0.78f,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = if (isTablet) 8.dp else 2.dp)
                    )

                    InfiniteWheelPicker(
                        itemCount = 60,
                        value = state.pickedSeconds,
                        revision = state.pickerRevision,
                        onValueChange = onSecondsChange,
                        itemHeight = itemHeight,
                        fontSize = wheelFontSize,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.width(wheelWidth)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isTablet && !isCompactHeight) 36.dp else 24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.pickedTotalMillis > 0L) {
                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClearPicked()
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(if (isTablet) 78.dp else 60.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 32.dp else 20.dp)
                ) {
                    Text(
                        text = "Clear",
                        fontSize = if (isTablet) 22.sp else 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStart()
                },
                enabled = state.pickedTotalMillis > 0L,
                shape = CircleShape,
                modifier = Modifier
                    .height(if (isTablet) 86.dp else 66.dp)
                    .widthIn(min = if (isTablet) 260.dp else 180.dp),
                contentPadding = PaddingValues(horizontal = if (isTablet) 44.dp else 28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Start timer",
                    modifier = Modifier.size(if (isTablet) 38.dp else 30.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Start Timer",
                    fontSize = if (isTablet) 26.sp else 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun WheelHeader(
    label: String,
    width: androidx.compose.ui.unit.Dp,
    isTablet: Boolean
) {
    Box(
        modifier = Modifier.width(width),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (isTablet) 16.sp else 12.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun TimerCountdownContent(
    state: TimerUiState,
    isTablet: Boolean,
    maxWidthDp: androidx.compose.ui.unit.Dp,
    hapticsEnabled: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onAddOneMinute: () -> Unit,
    onReset: () -> Unit,
    onRestart: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isFinished = state.phase == TimerPhase.FINISHED
    val isRunning = state.phase == TimerPhase.RUNNING

    val displayTotalSeconds = if (state.remainingMillis <= 0L) 0L else (state.remainingMillis + 999L) / 1000L
    val hours = (displayTotalSeconds / 3600L).toInt()
    val minutes = ((displayTotalSeconds % 3600L) / 60L).toInt()
    val seconds = (displayTotalSeconds % 60L).toInt()

    val rawProgress = if (state.totalMillis > 0L) {
        (state.remainingMillis.toFloat() / state.totalMillis.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(120),
        label = "timerProgress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "finishedPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val digitSp = when {
        maxWidthDp >= 1000.dp -> 156.sp
        maxWidthDp >= 800.dp -> 134.sp
        maxWidthDp >= 600.dp -> 108.sp
        maxWidthDp >= 420.dp -> 70.sp
        else -> 54.sp
    }

    val cardColor = if (isFinished) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = pulseAlpha)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (isTablet) 40.dp else 20.dp,
                end = if (isTablet) 40.dp else 20.dp,
                top = 24.dp,
                bottom = if (isTablet) 128.dp else 108.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(if (isTablet) 40.dp else 28.dp),
            color = cardColor,
            tonalElevation = 2.dp,
            modifier = Modifier.widthIn(max = 1080.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(
                    horizontal = if (isTablet) 56.dp else 24.dp,
                    vertical = if (isTablet) 42.dp else 26.dp
                )
            ) {
                Text(
                    text = "%02d:%02d:%02d".format(hours, minutes, seconds),
                    style = TextStyle(
                        fontSize = digitSp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isFinished) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(if (isTablet) 24.dp else 16.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTablet) 14.dp else 10.dp)
                        .clip(CircleShape),
                    color = if (isFinished) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }

        Spacer(modifier = Modifier.height(if (isTablet) 44.dp else 28.dp))

        if (isFinished) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRestart()
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(if (isTablet) 80.dp else 64.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 36.dp else 22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Restart",
                        modifier = Modifier.size(if (isTablet) 32.dp else 24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Restart",
                        fontSize = if (isTablet) 22.sp else 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .height(if (isTablet) 86.dp else 66.dp)
                        .widthIn(min = if (isTablet) 220.dp else 160.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 40.dp else 28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = "Dismiss",
                        modifier = Modifier.size(if (isTablet) 34.dp else 26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Dismiss",
                        fontSize = if (isTablet) 24.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            val primaryCorner by animateDpAsState(
                targetValue = if (isRunning) 26.dp else 44.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "timerCorner"
            )
            val primaryBg by animateColorAsState(
                targetValue = if (isRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                label = "timerPrimaryBg"
            )
            val primaryFg by animateColorAsState(
                targetValue = if (isRunning) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary,
                label = "timerPrimaryFg"
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(if (isTablet) 78.dp else 60.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 32.dp else 18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)
                    )
                    if (isTablet) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Reset", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isRunning) onPause() else onStart()
                    },
                    shape = RoundedCornerShape(primaryCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBg,
                        contentColor = primaryFg
                    ),
                    modifier = Modifier
                        .height(if (isTablet) 86.dp else 66.dp)
                        .widthIn(min = if (isTablet) 250.dp else 160.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 42.dp else 28.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Resume",
                        modifier = Modifier.size(if (isTablet) 38.dp else 30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isRunning) "Pause" else "Resume",
                        fontSize = if (isTablet) 26.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddOneMinute()
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(if (isTablet) 78.dp else 60.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 32.dp else 18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add 1 minute",
                        modifier = Modifier.size(if (isTablet) 28.dp else 22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "1m",
                        fontSize = if (isTablet) 22.sp else 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
