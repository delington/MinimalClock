package com.minimalclock

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { renderWidget(context, appWidgetManager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        renderWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in CLOCK_CHANGE_ACTIONS) {
            refreshAll(context)
        }
    }

    companion object {
        private val CLOCK_CHANGE_ACTIONS = setOf(
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            ACTION_DATE_REFRESH
        )

        private val clockIds = listOf(
            R.id.clock_sans_light, R.id.clock_sans_regular, R.id.clock_sans_medium, R.id.clock_sans_bold,
            R.id.clock_serif_light, R.id.clock_serif_regular, R.id.clock_serif_medium, R.id.clock_serif_bold,
            R.id.clock_mono_light, R.id.clock_mono_regular, R.id.clock_mono_medium, R.id.clock_mono_bold,
            R.id.clock_condensed_light, R.id.clock_condensed_regular, R.id.clock_condensed_medium, R.id.clock_condensed_bold,
            R.id.clock_black_light, R.id.clock_black_regular, R.id.clock_black_medium, R.id.clock_black_bold,
            R.id.clock_casual_light, R.id.clock_casual_regular, R.id.clock_casual_medium, R.id.clock_casual_bold,
            R.id.clock_cursive_light, R.id.clock_cursive_regular, R.id.clock_cursive_medium, R.id.clock_cursive_bold
        )

        private val blackSmallOutlineClockIds = listOf(
            R.id.clock_outline_black_small_sans_light,
            R.id.clock_outline_black_small_sans_regular,
            R.id.clock_outline_black_small_sans_medium,
            R.id.clock_outline_black_small_sans_bold,
            R.id.clock_outline_black_small_serif_light,
            R.id.clock_outline_black_small_serif_regular,
            R.id.clock_outline_black_small_serif_medium,
            R.id.clock_outline_black_small_serif_bold,
            R.id.clock_outline_black_small_mono_light,
            R.id.clock_outline_black_small_mono_regular,
            R.id.clock_outline_black_small_mono_medium,
            R.id.clock_outline_black_small_mono_bold,
            R.id.clock_outline_black_small_condensed_light,
            R.id.clock_outline_black_small_condensed_regular,
            R.id.clock_outline_black_small_condensed_medium,
            R.id.clock_outline_black_small_condensed_bold,
            R.id.clock_outline_black_small_black_light,
            R.id.clock_outline_black_small_black_regular,
            R.id.clock_outline_black_small_black_medium,
            R.id.clock_outline_black_small_black_bold,
            R.id.clock_outline_black_small_casual_light,
            R.id.clock_outline_black_small_casual_regular,
            R.id.clock_outline_black_small_casual_medium,
            R.id.clock_outline_black_small_casual_bold,
            R.id.clock_outline_black_small_cursive_light,
            R.id.clock_outline_black_small_cursive_regular,
            R.id.clock_outline_black_small_cursive_medium,
            R.id.clock_outline_black_small_cursive_bold
        )

        private val blackLargeOutlineClockIds = listOf(
            R.id.clock_outline_black_large_sans_light,
            R.id.clock_outline_black_large_sans_regular,
            R.id.clock_outline_black_large_sans_medium,
            R.id.clock_outline_black_large_sans_bold,
            R.id.clock_outline_black_large_serif_light,
            R.id.clock_outline_black_large_serif_regular,
            R.id.clock_outline_black_large_serif_medium,
            R.id.clock_outline_black_large_serif_bold,
            R.id.clock_outline_black_large_mono_light,
            R.id.clock_outline_black_large_mono_regular,
            R.id.clock_outline_black_large_mono_medium,
            R.id.clock_outline_black_large_mono_bold,
            R.id.clock_outline_black_large_condensed_light,
            R.id.clock_outline_black_large_condensed_regular,
            R.id.clock_outline_black_large_condensed_medium,
            R.id.clock_outline_black_large_condensed_bold,
            R.id.clock_outline_black_large_black_light,
            R.id.clock_outline_black_large_black_regular,
            R.id.clock_outline_black_large_black_medium,
            R.id.clock_outline_black_large_black_bold,
            R.id.clock_outline_black_large_casual_light,
            R.id.clock_outline_black_large_casual_regular,
            R.id.clock_outline_black_large_casual_medium,
            R.id.clock_outline_black_large_casual_bold,
            R.id.clock_outline_black_large_cursive_light,
            R.id.clock_outline_black_large_cursive_regular,
            R.id.clock_outline_black_large_cursive_medium,
            R.id.clock_outline_black_large_cursive_bold
        )

        private val whiteSmallOutlineClockIds = listOf(
            R.id.clock_outline_white_small_sans_light,
            R.id.clock_outline_white_small_sans_regular,
            R.id.clock_outline_white_small_sans_medium,
            R.id.clock_outline_white_small_sans_bold,
            R.id.clock_outline_white_small_serif_light,
            R.id.clock_outline_white_small_serif_regular,
            R.id.clock_outline_white_small_serif_medium,
            R.id.clock_outline_white_small_serif_bold,
            R.id.clock_outline_white_small_mono_light,
            R.id.clock_outline_white_small_mono_regular,
            R.id.clock_outline_white_small_mono_medium,
            R.id.clock_outline_white_small_mono_bold,
            R.id.clock_outline_white_small_condensed_light,
            R.id.clock_outline_white_small_condensed_regular,
            R.id.clock_outline_white_small_condensed_medium,
            R.id.clock_outline_white_small_condensed_bold,
            R.id.clock_outline_white_small_black_light,
            R.id.clock_outline_white_small_black_regular,
            R.id.clock_outline_white_small_black_medium,
            R.id.clock_outline_white_small_black_bold,
            R.id.clock_outline_white_small_casual_light,
            R.id.clock_outline_white_small_casual_regular,
            R.id.clock_outline_white_small_casual_medium,
            R.id.clock_outline_white_small_casual_bold,
            R.id.clock_outline_white_small_cursive_light,
            R.id.clock_outline_white_small_cursive_regular,
            R.id.clock_outline_white_small_cursive_medium,
            R.id.clock_outline_white_small_cursive_bold
        )

        private val whiteLargeOutlineClockIds = listOf(
            R.id.clock_outline_white_large_sans_light,
            R.id.clock_outline_white_large_sans_regular,
            R.id.clock_outline_white_large_sans_medium,
            R.id.clock_outline_white_large_sans_bold,
            R.id.clock_outline_white_large_serif_light,
            R.id.clock_outline_white_large_serif_regular,
            R.id.clock_outline_white_large_serif_medium,
            R.id.clock_outline_white_large_serif_bold,
            R.id.clock_outline_white_large_mono_light,
            R.id.clock_outline_white_large_mono_regular,
            R.id.clock_outline_white_large_mono_medium,
            R.id.clock_outline_white_large_mono_bold,
            R.id.clock_outline_white_large_condensed_light,
            R.id.clock_outline_white_large_condensed_regular,
            R.id.clock_outline_white_large_condensed_medium,
            R.id.clock_outline_white_large_condensed_bold,
            R.id.clock_outline_white_large_black_light,
            R.id.clock_outline_white_large_black_regular,
            R.id.clock_outline_white_large_black_medium,
            R.id.clock_outline_white_large_black_bold,
            R.id.clock_outline_white_large_casual_light,
            R.id.clock_outline_white_large_casual_regular,
            R.id.clock_outline_white_large_casual_medium,
            R.id.clock_outline_white_large_casual_bold,
            R.id.clock_outline_white_large_cursive_light,
            R.id.clock_outline_white_large_cursive_regular,
            R.id.clock_outline_white_large_cursive_medium,
            R.id.clock_outline_white_large_cursive_bold
        )

        private val allClockIds = clockIds + blackSmallOutlineClockIds +
            blackLargeOutlineClockIds + whiteSmallOutlineClockIds + whiteLargeOutlineClockIds

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, ClockWidgetProvider::class.java)
            manager.getAppWidgetIds(provider).forEach { renderWidget(context, manager, it) }
        }

        private fun renderWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val settings = ClockSettings.load(context)
            val views = RemoteViews(context.packageName, R.layout.clock_widget)
            val options = manager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density
            val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
                .takeIf { it > 0 } ?: DEFAULT_WIDTH_DP
            val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
                .takeIf { it > 0 } ?: DEFAULT_HEIGHT_DP

            views.setImageViewBitmap(
                R.id.widget_background,
                makeBackground(
                    max(1, (widthDp * density).toInt()),
                    max(1, (heightDp * density).toInt()),
                    android.graphics.Color.argb(
                        (settings.backgroundOpacity * 255) / 100,
                        android.graphics.Color.red(settings.backgroundColor),
                        android.graphics.Color.green(settings.backgroundColor),
                        android.graphics.Color.blue(settings.backgroundColor)
                    ),
                    settings.cornerRadius * density
                )
            )
            views.setTextViewText(R.id.widget_date, ClockSettings.formatDate(settings))
            views.setTextColor(R.id.widget_date, settings.textColor)
            views.setTextViewTextSize(
                R.id.widget_date,
                TypedValue.COMPLEX_UNIT_SP,
                settings.dateTextSize.toFloat()
            )

            val textSize = if (settings.autoSize) {
                calculateTextSizeSp(
                    widthDp,
                    heightDp,
                    density,
                    settings.fontFamily,
                    settings.fontWeight,
                    settings.dateTextSize
                )
            } else {
                FIXED_TEXT_SIZE_SP
            }
            val selectedClock = if (settings.outlineEnabled) {
                outlineClockId(
                    settings.fontFamily,
                    settings.fontWeight,
                    settings.textColor,
                    textSize
                )
            } else {
                clockId(settings.fontFamily, settings.fontWeight)
            }
            allClockIds.forEach { id ->
                views.setViewVisibility(
                    id,
                    if (id == selectedClock) View.VISIBLE else View.GONE
                )
            }
            views.setTextViewTextSize(selectedClock, TypedValue.COMPLEX_UNIT_SP, textSize)
            views.setTextColor(selectedClock, settings.textColor)
            val settingsIntent = Intent(context, SettingsActivity::class.java)
            val settingsPendingIntent = PendingIntent.getActivity(
                context,
                0,
                settingsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, settingsPendingIntent)
            manager.updateAppWidget(appWidgetId, views)
            scheduleDateRefresh(context)
        }

        private fun scheduleDateRefresh(context: Context) {
            val nextMidnight = LocalDate.now()
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            val refreshIntent = Intent(context, ClockWidgetProvider::class.java)
                .setAction(ACTION_DATE_REFRESH)
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                DATE_REFRESH_REQUEST_CODE,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarms.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextMidnight,
                refreshPendingIntent
            )
        }

        private fun makeBackground(
            width: Int,
            height: Int,
            color: Int,
            radius: Float
        ): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            if (color == android.graphics.Color.TRANSPARENT) return bitmap
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val safeRadius = min(radius, min(width, height) / 2f)
            canvas.drawRoundRect(
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                safeRadius,
                safeRadius,
                paint
            )
            return bitmap
        }

        private fun calculateTextSizeSp(
            widthDp: Int,
            heightDp: Int,
            density: Float,
            family: String,
            weight: String,
            dateTextSize: Int
        ): Float {
            val availableWidth = (widthDp - CONTENT_INSET_DP * 2) * density
            val availableHeight =
                (heightDp - CONTENT_INSET_DP * 2 - dateTextSize - DATE_LINE_EXTRA_HEIGHT_DP) *
                    density
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = typefaceFor(family, weight)
            }
            var low = MIN_TEXT_SIZE_SP
            var high = MAX_TEXT_SIZE_SP
            repeat(14) {
                val candidate = (low + high) / 2f
                paint.textSize = candidate * density
                val metrics = paint.fontMetrics
                val fits = paint.measureText(SAMPLE_TIME) <= availableWidth &&
                    metrics.descent - metrics.ascent <= availableHeight
                if (fits) low = candidate else high = candidate
            }
            return low
        }

        private fun clockId(family: String, weight: String): Int {
            val familyIndex = ClockSettings.FONT_FAMILIES.indexOf(family).coerceAtLeast(0)
            val weightIndex = ClockSettings.FONT_WEIGHTS.indexOf(weight).coerceAtLeast(0)
            return clockIds[familyIndex * WEIGHTS_PER_FAMILY + weightIndex]
        }

        private fun outlineClockId(
            family: String,
            weight: String,
            textColor: Int,
            textSizeSp: Float
        ): Int {
            val familyIndex = ClockSettings.FONT_FAMILIES.indexOf(family).coerceAtLeast(0)
            val weightIndex = ClockSettings.FONT_WEIGHTS.indexOf(weight).coerceAtLeast(0)
            val clockIndex = familyIndex * WEIGHTS_PER_FAMILY + weightIndex
            val isBlackOutline =
                ClockSettings.outlineColor(textColor) == android.graphics.Color.BLACK
            val isLargeOutline =
                ClockSettings.outlineRadiusPx(textSizeSp) == ClockSettings.LARGE_OUTLINE_RADIUS_PX
            return when {
                isBlackOutline && isLargeOutline -> blackLargeOutlineClockIds[clockIndex]
                isBlackOutline -> blackSmallOutlineClockIds[clockIndex]
                isLargeOutline -> whiteLargeOutlineClockIds[clockIndex]
                else -> whiteSmallOutlineClockIds[clockIndex]
            }
        }

        private fun typefaceFor(family: String, weight: String): Typeface {
            val typefaceFamily = ClockSettings.typefaceFamily(family)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val weightValue = when (weight) {
                    ClockSettings.WEIGHT_LIGHT -> 300
                    ClockSettings.WEIGHT_MEDIUM -> 500
                    ClockSettings.WEIGHT_BOLD -> 700
                    else -> 400
                }
                return Typeface.create(
                    Typeface.create(typefaceFamily, Typeface.NORMAL),
                    weightValue,
                    false
                )
            }
            val resolvedFamily = when {
                family == ClockSettings.FONT_SANS && weight == ClockSettings.WEIGHT_LIGHT ->
                    "sans-serif-light"
                family == ClockSettings.FONT_SANS && weight == ClockSettings.WEIGHT_MEDIUM ->
                    "sans-serif-medium"
                else -> typefaceFamily
            }
            val typefaceStyle = if (weight == ClockSettings.WEIGHT_BOLD) {
                Typeface.BOLD
            } else {
                Typeface.NORMAL
            }
            return Typeface.create(resolvedFamily, typefaceStyle)
        }

        private const val DEFAULT_WIDTH_DP = 250
        private const val DEFAULT_HEIGHT_DP = 110
        private const val CONTENT_INSET_DP = 4
        private const val DATE_LINE_EXTRA_HEIGHT_DP = 2
        private const val FIXED_TEXT_SIZE_SP = 56f
        private const val MIN_TEXT_SIZE_SP = 8f
        private const val MAX_TEXT_SIZE_SP = 180f
        private const val SAMPLE_TIME = "88:88"
        private const val WEIGHTS_PER_FAMILY = 4
        private const val ACTION_DATE_REFRESH = "com.minimalclock.ACTION_DATE_REFRESH"
        private const val DATE_REFRESH_REQUEST_CODE = 1001
    }
}
