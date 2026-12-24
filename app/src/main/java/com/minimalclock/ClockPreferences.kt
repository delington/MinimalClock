package com.minimalclock

import android.content.Context
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClockSettings(
    val textColor: Int = android.graphics.Color.WHITE,
    val backgroundColor: Int = android.graphics.Color.rgb(24, 31, 42),
    val transparentBackground: Boolean = true,
    val fontFamily: String = FONT_SANS,
    val fontWeight: String = WEIGHT_LIGHT,
    val dateLanguage: String = DATE_LANGUAGE_ENGLISH,
    val dateFormat: String = DATE_FORMAT_COMPACT,
    val dateTextSize: Int = DEFAULT_DATE_TEXT_SIZE_SP,
    val cornerRadius: Int = 16,
    val autoSize: Boolean = true
) {
    companion object {
        const val FONT_SANS = "sans"
        const val FONT_SERIF = "serif"
        const val FONT_MONO = "mono"
        const val FONT_CONDENSED = "condensed"
        const val FONT_BLACK = "black"
        const val FONT_CASUAL = "casual"
        const val FONT_CURSIVE = "cursive"
        const val WEIGHT_LIGHT = "light"
        const val WEIGHT_REGULAR = "regular"
        const val WEIGHT_MEDIUM = "medium"
        const val WEIGHT_BOLD = "bold"
        const val DATE_LANGUAGE_ENGLISH = "en"
        const val DATE_LANGUAGE_HUNGARIAN = "hu"
        const val DATE_FORMAT_COMPACT = "compact"
        const val DATE_FORMAT_FULL = "full"
        const val DATE_FORMAT_NUMERIC = "numeric"
        const val MIN_DATE_TEXT_SIZE_SP = 12
        const val MAX_DATE_TEXT_SIZE_SP = 24
        const val DEFAULT_DATE_TEXT_SIZE_SP = 16

        val FONT_FAMILIES = listOf(
            FONT_SANS,
            FONT_SERIF,
            FONT_MONO,
            FONT_CONDENSED,
            FONT_BLACK,
            FONT_CASUAL,
            FONT_CURSIVE
        )

        val FONT_WEIGHTS = listOf(
            WEIGHT_LIGHT,
            WEIGHT_REGULAR,
            WEIGHT_MEDIUM,
            WEIGHT_BOLD
        )

        fun load(context: Context): ClockSettings {
            val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            val savedFontFamily = preferences.getString(KEY_FONT_FAMILY, FONT_SANS) ?: FONT_SANS
            val savedFontWeight = preferences.getString(KEY_FONT_WEIGHT, WEIGHT_LIGHT) ?: WEIGHT_LIGHT
            val savedDateLanguage = preferences.getString(
                KEY_DATE_LANGUAGE,
                DATE_LANGUAGE_ENGLISH
            ) ?: DATE_LANGUAGE_ENGLISH
            val savedDateFormat = preferences.getString(
                KEY_DATE_FORMAT,
                DATE_FORMAT_COMPACT
            ) ?: DATE_FORMAT_COMPACT
            return ClockSettings(
                textColor = preferences.getInt(KEY_TEXT_COLOR, android.graphics.Color.WHITE),
                backgroundColor = preferences.getInt(
                    KEY_BACKGROUND_COLOR,
                    android.graphics.Color.rgb(24, 31, 42)
                ),
                transparentBackground = preferences.getBoolean(KEY_TRANSPARENT, true),
                fontFamily = savedFontFamily.takeIf { it in FONT_FAMILIES } ?: FONT_SANS,
                fontWeight = savedFontWeight.takeIf { it in FONT_WEIGHTS } ?: WEIGHT_LIGHT,
                dateLanguage = savedDateLanguage.takeIf {
                    it == DATE_LANGUAGE_HUNGARIAN
                } ?: DATE_LANGUAGE_ENGLISH,
                dateFormat = savedDateFormat.takeIf {
                    it in listOf(DATE_FORMAT_COMPACT, DATE_FORMAT_FULL, DATE_FORMAT_NUMERIC)
                } ?: DATE_FORMAT_COMPACT,
                dateTextSize = normalizeDateTextSize(
                    preferences.getInt(KEY_DATE_TEXT_SIZE, DEFAULT_DATE_TEXT_SIZE_SP)
                ),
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
                .putString(KEY_DATE_LANGUAGE, settings.dateLanguage)
                .putString(KEY_DATE_FORMAT, settings.dateFormat)
                .putInt(KEY_DATE_TEXT_SIZE, normalizeDateTextSize(settings.dateTextSize))
                .putInt(KEY_CORNER_RADIUS, settings.cornerRadius.coerceIn(0, 32))
                .putBoolean(KEY_AUTO_SIZE, settings.autoSize)
                .apply()
        }

        fun normalizeDateTextSize(size: Int): Int =
            size.coerceIn(MIN_DATE_TEXT_SIZE_SP, MAX_DATE_TEXT_SIZE_SP)

        fun composeFontFamily(family: String): androidx.compose.ui.text.font.FontFamily =
            androidx.compose.ui.text.font.FontFamily(
                android.graphics.Typeface.create(typefaceFamily(family), android.graphics.Typeface.NORMAL)
            )

        fun composeFontWeight(weight: String): androidx.compose.ui.text.font.FontWeight =
            when (weight) {
                WEIGHT_REGULAR -> androidx.compose.ui.text.font.FontWeight.Normal
                WEIGHT_MEDIUM -> androidx.compose.ui.text.font.FontWeight.Medium
                WEIGHT_BOLD -> androidx.compose.ui.text.font.FontWeight.Bold
                else -> androidx.compose.ui.text.font.FontWeight.Light
            }

        fun composeColor(color: Int): Color = Color(color)

        fun typefaceFamily(family: String): String = when (family) {
            FONT_SERIF -> "serif"
            FONT_MONO -> "monospace"
            FONT_CONDENSED -> "sans-serif-condensed"
            FONT_BLACK -> "sans-serif-black"
            FONT_CASUAL -> "casual"
            FONT_CURSIVE -> "cursive"
            else -> "sans-serif"
        }

        fun formatDate(settings: ClockSettings, date: LocalDate = LocalDate.now()): String {
            val isHungarian = settings.dateLanguage == DATE_LANGUAGE_HUNGARIAN
            val locale = if (isHungarian) Locale.forLanguageTag("hu") else Locale.ENGLISH
            val pattern = when (settings.dateFormat) {
                DATE_FORMAT_FULL -> if (isHungarian) {
                    "yyyy. MMMM d., EEEE"
                } else {
                    "EEEE, MMMM d, yyyy"
                }
                DATE_FORMAT_NUMERIC -> if (isHungarian) "yyyy. MM. dd." else "MM/dd/yyyy"
                else -> if (isHungarian) "EEE, MMM d." else "EEE, MMM d"
            }
            return date.format(DateTimeFormatter.ofPattern(pattern, locale))
        }

        private const val PREFERENCES_NAME = "minimal_clock_settings"
        private const val KEY_TEXT_COLOR = "text_color"
        private const val KEY_BACKGROUND_COLOR = "background_color"
        private const val KEY_TRANSPARENT = "transparent_background"
        private const val KEY_FONT_FAMILY = "font_family"
        private const val KEY_FONT_WEIGHT = "font_weight"
        private const val KEY_DATE_LANGUAGE = "date_language"
        private const val KEY_DATE_FORMAT = "date_format"
        private const val KEY_DATE_TEXT_SIZE = "date_text_size"
        private const val KEY_CORNER_RADIUS = "corner_radius"
        private const val KEY_AUTO_SIZE = "auto_size"
    }
}
