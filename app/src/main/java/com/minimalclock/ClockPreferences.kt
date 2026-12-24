package com.minimalclock

import android.content.Context
import androidx.compose.ui.graphics.Color

data class ClockSettings(
    val textColor: Int = android.graphics.Color.WHITE,
    val backgroundColor: Int = android.graphics.Color.rgb(24, 31, 42),
    val transparentBackground: Boolean = true,
    val fontFamily: String = FONT_SANS,
    val fontWeight: String = WEIGHT_LIGHT,
    val cornerRadius: Int = 16,
    val autoSize: Boolean = true
) {
    companion object {
        const val FONT_SANS = "sans"
        const val FONT_SERIF = "serif"
        const val FONT_MONO = "mono"
        const val WEIGHT_LIGHT = "light"
        const val WEIGHT_REGULAR = "regular"
        const val WEIGHT_MEDIUM = "medium"
        const val WEIGHT_BOLD = "bold"

        fun load(context: Context): ClockSettings {
            val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            return ClockSettings(
                textColor = preferences.getInt(KEY_TEXT_COLOR, android.graphics.Color.WHITE),
                backgroundColor = preferences.getInt(
                    KEY_BACKGROUND_COLOR,
                    android.graphics.Color.rgb(24, 31, 42)
                ),
                transparentBackground = preferences.getBoolean(KEY_TRANSPARENT, true),
                fontFamily = preferences.getString(KEY_FONT_FAMILY, FONT_SANS) ?: FONT_SANS,
                fontWeight = preferences.getString(KEY_FONT_WEIGHT, WEIGHT_LIGHT) ?: WEIGHT_LIGHT,
                cornerRadius = preferences.getInt(KEY_CORNER_RADIUS, 16).coerceIn(0, 32),
                autoSize = preferences.getBoolean(KEY_AUTO_SIZE, true)
            )
        }

        fun save(context: Context, settings: ClockSettings) {
            context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_TEXT_COLOR, settings.textColor)
                .putInt(KEY_BACKGROUND_COLOR, settings.backgroundColor)
                .putBoolean(KEY_TRANSPARENT, settings.transparentBackground)
                .putString(KEY_FONT_FAMILY, settings.fontFamily)
                .putString(KEY_FONT_WEIGHT, settings.fontWeight)
                .putInt(KEY_CORNER_RADIUS, settings.cornerRadius.coerceIn(0, 32))
                .putBoolean(KEY_AUTO_SIZE, settings.autoSize)
                .apply()
        }

        fun composeFontFamily(family: String): androidx.compose.ui.text.font.FontFamily =
            when (family) {
                FONT_SERIF -> androidx.compose.ui.text.font.FontFamily.Serif
                FONT_MONO -> androidx.compose.ui.text.font.FontFamily.Monospace
                else -> androidx.compose.ui.text.font.FontFamily.SansSerif
            }

        fun composeFontWeight(weight: String): androidx.compose.ui.text.font.FontWeight =
            when (weight) {
                WEIGHT_REGULAR -> androidx.compose.ui.text.font.FontWeight.Normal
                WEIGHT_MEDIUM -> androidx.compose.ui.text.font.FontWeight.Medium
                WEIGHT_BOLD -> androidx.compose.ui.text.font.FontWeight.Bold
                else -> androidx.compose.ui.text.font.FontWeight.Light
            }

        fun composeColor(color: Int): Color = Color(color)

        private const val PREFERENCES_NAME = "minimal_clock_settings"
        private const val KEY_TEXT_COLOR = "text_color"
        private const val KEY_BACKGROUND_COLOR = "background_color"
        private const val KEY_TRANSPARENT = "transparent_background"
        private const val KEY_FONT_FAMILY = "font_family"
        private const val KEY_FONT_WEIGHT = "font_weight"
        private const val KEY_CORNER_RADIUS = "corner_radius"
        private const val KEY_AUTO_SIZE = "auto_size"
    }
}
