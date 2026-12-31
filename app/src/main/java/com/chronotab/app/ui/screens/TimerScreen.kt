package com.chronotab.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
        isTablet && !isCompactHeight -> 116.dp
        isTablet -> 94.dp
        else -> 76.dp
    }
    val wheelFontSize = when {
        maxWidthDp >= 900.dp && !isCompactHeight -> 110.sp
        maxWidthDp >= 600.dp && !isCompactHeight -> 92.sp
        maxWidthDp >= 600.dp -> 76.sp
        else -> 56.sp
    }
    val wheelWidth = when {
        maxWidthDp >= 900.dp -> 220.dp
        maxWidthDp >= 600.dp -> 176.dp
        else -> 98.dp
    }

    val btnHeight = if (isTablet) 96.dp else 72.dp
    val btnWidth = if (isTablet) 260.dp else 164.dp
    val btnIconSize = if (isTablet) 36.dp else 28.dp
    val btnFontSize = if (isTablet) 26.sp else 20.sp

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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            WheelHeader("HOURS", wheelWidth, isTablet)
            Spacer(modifier = Modifier.width(if (isTablet) 36.dp else 18.dp))
            WheelHeader("MINUTES", wheelWidth, isTablet)
            Spacer(modifier = Modifier.width(if (isTablet) 36.dp else 18.dp))
            WheelHeader("SECONDS", wheelWidth, isTablet)
        }

        Spacer(modifier = Modifier.height(8.dp))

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
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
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
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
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

        Spacer(modifier = Modifier.height(if (isTablet && !isCompactHeight) 36.dp else 24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClearPicked()
                },
                enabled = state.pickedTotalMillis > 0L,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .height(btnHeight)
                    .width(btnWidth),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    modifier = Modifier.size(btnIconSize)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Clear",
                    fontSize = btnFontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Button(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStart()
                },
                enabled = state.pickedTotalMillis > 0L,
                shape = CircleShape,
                modifier = Modifier
                    .height(btnHeight)
                    .width(btnWidth),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Start",
                    modifier = Modifier.size(btnIconSize)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Start",
                    fontSize = btnFontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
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
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
        maxWidthDp >= 1000.dp -> 168.sp
        maxWidthDp >= 800.dp -> 144.sp
        maxWidthDp >= 600.dp -> 114.sp
        maxWidthDp >= 420.dp -> 72.sp
        else -> 54.sp
    }

    val btnHeight = if (isTablet) 96.dp else 72.dp
    val btnWidth = if (isTablet) 260.dp else 164.dp
    val btnIconSize = if (isTablet) 36.dp else 28.dp
    val btnFontSize = if (isTablet) 26.sp else 20.sp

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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 880.dp)
        ) {
            Text(
                text = "%02d:%02d:%02d".format(hours, minutes, seconds),
                style = TextStyle(
                    fontSize = digitSp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (isFinished) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                maxLines = 1,
                modifier = if (isFinished) Modifier.alpha(pulseAlpha) else Modifier
            )

            Spacer(modifier = Modifier.height(if (isTablet) 28.dp else 18.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(if (isTablet) 10.dp else 8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }

        Spacer(modifier = Modifier.height(if (isTablet) 52.dp else 32.dp))

        if (isFinished) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRestart()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .height(btnHeight)
                        .width(btnWidth),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Restart",
                        modifier = Modifier.size(btnIconSize)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Restart",
                        fontSize = btnFontSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .height(btnHeight)
                        .width(btnWidth),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = "Dismiss",
                        modifier = Modifier.size(btnIconSize)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Dismiss",
                        fontSize = btnFontSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        } else {
            val primaryBg by animateColorAsState(
                targetValue = if (isRunning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                label = "timerPrimaryBg"
            )
            val primaryFg by animateColorAsState(
                targetValue = if (isRunning) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
                label = "timerPrimaryFg"
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .height(btnHeight)
                        .width(btnWidth),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(btnIconSize)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Reset",
                        fontSize = btnFontSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isRunning) onPause() else onStart()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBg,
                        contentColor = primaryFg
                    ),
                    modifier = Modifier
                        .height(btnHeight)
                        .width(btnWidth),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Resume",
                        modifier = Modifier.size(btnIconSize)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isRunning) "Pause" else "Resume",
                        fontSize = btnFontSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
