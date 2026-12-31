package com.chronotab.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronotab.app.StopwatchUiState

@Composable
fun StopwatchScreen(
    state: StopwatchUiState,
    hapticsEnabled: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val totalSeconds = state.elapsedMillis / 1000L
    val hours = (totalSeconds / 3600L).toInt()
    val minutes = ((totalSeconds % 3600L) / 60L).toInt()
    val seconds = (totalSeconds % 60L).toInt()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val isTablet = maxWidth >= 600.dp

        val digitSp = when {
            maxWidth >= 1000.dp && maxHeight >= 600.dp -> 156.sp
            maxWidth >= 800.dp && maxHeight >= 520.dp -> 134.sp
            maxWidth >= 600.dp -> 108.sp
            maxWidth >= 420.dp -> 70.sp
            else -> 54.sp
        }
        val unitSp = if (isTablet) 16.sp else 12.sp
        val primaryBtnHeight = if (isTablet) 86.dp else 66.dp
        val secondaryBtnHeight = if (isTablet) 78.dp else 60.dp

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
            // Massive clean HH:MM:SS display card
            Surface(
                shape = RoundedCornerShape(if (isTablet) 40.dp else 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 2.dp,
                modifier = Modifier.widthIn(max = 1080.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(
                        horizontal = if (isTablet) 56.dp else 24.dp,
                        vertical = if (isTablet) 42.dp else 26.dp
                    )
                ) {
                    TimeSegment(
                        value = "%02d".format(hours),
                        label = "HOURS",
                        digitSp = digitSp,
                        unitSp = unitSp
                    )
                    ColonSeparator(digitSp = digitSp, isActive = state.isRunning)
                    TimeSegment(
                        value = "%02d".format(minutes),
                        label = "MINUTES",
                        digitSp = digitSp,
                        unitSp = unitSp
                    )
                    ColonSeparator(digitSp = digitSp, isActive = state.isRunning)
                    TimeSegment(
                        value = "%02d".format(seconds),
                        label = "SECONDS",
                        digitSp = digitSp,
                        unitSp = unitSp
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isTablet) 44.dp else 28.dp))

            val primaryCorner by animateDpAsState(
                targetValue = if (state.isRunning) 26.dp else 44.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "primaryCorner"
            )
            val primaryBg by animateColorAsState(
                targetValue = if (state.isRunning) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                label = "primaryBg"
            )
            val primaryFg by animateColorAsState(
                targetValue = if (state.isRunning) {
                    MaterialTheme.colorScheme.onTertiary
                } else {
                    MaterialTheme.colorScheme.onPrimary
                },
                label = "primaryFg"
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    enabled = state.elapsedMillis > 0L,
                    shape = CircleShape,
                    modifier = Modifier.height(secondaryBtnHeight),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 36.dp else 22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)
                    )
                    if (isTablet) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Reset",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggle()
                    },
                    shape = RoundedCornerShape(primaryCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBg,
                        contentColor = primaryFg
                    ),
                    modifier = Modifier
                        .height(primaryBtnHeight)
                        .widthIn(min = if (isTablet) 260.dp else 176.dp),
                    contentPadding = PaddingValues(horizontal = if (isTablet) 44.dp else 28.dp)
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isRunning) "Pause" else "Start",
                        modifier = Modifier.size(if (isTablet) 38.dp else 30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (state.isRunning) "Pause" else if (state.elapsedMillis > 0L) "Resume" else "Start",
                        fontSize = if (isTablet) 26.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSegment(
    value: String,
    label: String,
    digitSp: androidx.compose.ui.unit.TextUnit,
    unitSp: androidx.compose.ui.unit.TextUnit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = TextStyle(
                fontSize = digitSp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = unitSp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ColonSeparator(
    digitSp: androidx.compose.ui.unit.TextUnit,
    isActive: Boolean
) {
    Text(
        text = ":",
        style = TextStyle(
            fontSize = digitSp * 0.85f,
            fontWeight = FontWeight.SemiBold
        ),
        color = if (isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        },
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}
