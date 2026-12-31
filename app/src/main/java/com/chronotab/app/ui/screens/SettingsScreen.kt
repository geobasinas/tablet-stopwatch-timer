package com.chronotab.app.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronotab.app.data.AccentPalette
import com.chronotab.app.data.AppSettings
import com.chronotab.app.data.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAmoledBlackChange: (Boolean) -> Unit,
    onAccentPaletteChange: (AccentPalette) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onTimerSoundChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTablet = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = if (isTablet) 40.dp else 20.dp,
                    end = if (isTablet) 40.dp else 20.dp,
                    top = if (isTablet) 36.dp else 24.dp,
                    bottom = if (isTablet) 130.dp else 112.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                verticalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 18.dp)
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = if (isTablet) 42.sp else 32.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(if (isTablet) 32.dp else 24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(if (isTablet) 28.dp else 20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = "Theme & Colors",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (isTablet) 24.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Appearance",
                                fontSize = if (isTablet) 19.sp else 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                ThemeMode.entries.forEachIndexed { index, mode ->
                                    val icon = when (mode) {
                                        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                                    }
                                    SegmentedButton(
                                        selected = settings.themeMode == mode,
                                        onClick = { onThemeModeChange(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = ThemeMode.entries.size
                                        ),
                                        icon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(if (isTablet) 22.dp else 18.dp)
                                            )
                                        },
                                        modifier = Modifier.height(if (isTablet) 56.dp else 48.dp)
                                    ) {
                                        Text(
                                            text = mode.label,
                                            fontSize = if (isTablet) 18.sp else 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        SettingsToggleRow(
                            title = "Pure Black Dark Mode (AMOLED)",
                            subtitle = "Use true black backgrounds when dark mode is active",
                            checked = settings.amoledBlack,
                            onCheckedChange = onAmoledBlackChange,
                            isTablet = isTablet
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Color Palette",
                                fontSize = if (isTablet) 19.sp else 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val availablePalettes = AccentPalette.entries.filter {
                                it != AccentPalette.DYNAMIC || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(if (isTablet) 14.dp else 10.dp),
                                verticalArrangement = Arrangement.spacedBy(if (isTablet) 14.dp else 10.dp)
                            ) {
                                availablePalettes.forEach { palette ->
                                    val selected = settings.accentPalette == palette
                                    ColorPaletteChip(
                                        palette = palette,
                                        selected = selected,
                                        isTablet = isTablet,
                                        onClick = { onAccentPaletteChange(palette) }
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(if (isTablet) 32.dp else 24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(if (isTablet) 28.dp else 20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Tablet & Timer",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (isTablet) 24.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )

                        SettingsToggleRow(
                            title = "Keep Screen Awake",
                            subtitle = "Prevent the tablet display from sleeping while ChronoTab is open",
                            checked = settings.keepScreenOn,
                            onCheckedChange = onKeepScreenOnChange,
                            isTablet = isTablet
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        SettingsToggleRow(
                            title = "Timer Alarm Sound",
                            subtitle = "Play an alarm tone when the countdown reaches 00:00:00",
                            checked = settings.timerSoundEnabled,
                            onCheckedChange = onTimerSoundChange,
                            isTablet = isTablet
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        SettingsToggleRow(
                            title = "Haptic Feedback",
                            subtitle = "Subtle tactile ticks when dragging the infinite timer wheels",
                            checked = settings.hapticFeedbackEnabled,
                            onCheckedChange = onHapticFeedbackChange,
                            isTablet = isTablet
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPaletteChip(
    palette: AccentPalette,
    selected: Boolean,
    isTablet: Boolean,
    onClick: () -> Unit
) {
    val swatchColor = if (palette == AccentPalette.DYNAMIC) {
        MaterialTheme.colorScheme.primary
    } else {
        Color(palette.previewHex)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (isTablet) 18.dp else 14.dp,
                vertical = if (isTablet) 14.dp else 10.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .size(if (isTablet) 32.dp else 26.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else Color.White.copy(alpha = 0.4f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(if (isTablet) 18.dp else 15.dp)
                    )
                } else if (palette == AccentPalette.DYNAMIC) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (isTablet) 16.dp else 14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(if (isTablet) 12.dp else 8.dp))
            Text(
                text = palette.label,
                fontSize = if (isTablet) 17.sp else 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isTablet: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                fontSize = if (isTablet) 19.sp else 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = if (isTablet) 15.sp else 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
