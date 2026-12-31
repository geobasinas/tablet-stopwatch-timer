package com.chronotab.app.data

import android.content.Context
import android.os.Build

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AccentPalette(val label: String, val previewHex: Long) {
    DYNAMIC("Dynamic (Wallpaper)", 0xFF4285F4),
    GOOGLE_BLUE("Google Blue", 0xFF1A73E8),
    SAGE_GREEN("Sage Green", 0xFF2E7D52),
    SUNSET_CORAL("Sunset Coral", 0xFFD9534F),
    ROYAL_VIOLET("Royal Violet", 0xFF6750A4),
    AMBER_GOLD("Amber Gold", 0xFFC77700),
    TEAL_OCEAN("Teal Ocean", 0xFF00796B)
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoledBlack: Boolean = false,
    val accentPalette: AccentPalette = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        AccentPalette.DYNAMIC
    } else {
        AccentPalette.GOOGLE_BLUE
    },
    val keepScreenOn: Boolean = true,
    val timerSoundEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("chronotab_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val defaultPalette = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AccentPalette.DYNAMIC.name
        } else {
            AccentPalette.GOOGLE_BLUE.name
        }
        val themeMode = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)

        val palette = runCatching {
            AccentPalette.valueOf(prefs.getString(KEY_PALETTE, defaultPalette) ?: defaultPalette)
        }.getOrDefault(AccentPalette.GOOGLE_BLUE)

        return AppSettings(
            themeMode = themeMode,
            amoledBlack = prefs.getBoolean(KEY_AMOLED_BLACK, false),
            accentPalette = palette,
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            timerSoundEnabled = prefs.getBoolean(KEY_TIMER_SOUND, true),
            hapticFeedbackEnabled = prefs.getBoolean(KEY_HAPTIC, true)
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, settings.themeMode.name)
            .putBoolean(KEY_AMOLED_BLACK, settings.amoledBlack)
            .putString(KEY_PALETTE, settings.accentPalette.name)
            .putBoolean(KEY_KEEP_SCREEN_ON, settings.keepScreenOn)
            .putBoolean(KEY_TIMER_SOUND, settings.timerSoundEnabled)
            .putBoolean(KEY_HAPTIC, settings.hapticFeedbackEnabled)
            .apply()
    }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_AMOLED_BLACK = "amoled_black"
        const val KEY_PALETTE = "accent_palette"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_TIMER_SOUND = "timer_sound"
        const val KEY_HAPTIC = "haptic_feedback"
    }
}
