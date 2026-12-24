package com.minimalclock

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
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
            Intent.ACTION_BOOT_COMPLETED
        )

        private val clockIds = listOf(
            R.id.clock_sans_light, R.id.clock_sans_regular,
            R.id.clock_sans_medium, R.id.clock_sans_bold,
            R.id.clock_serif_light, R.id.clock_serif_regular,
            R.id.clock_serif_medium, R.id.clock_serif_bold,
            R.id.clock_mono_light, R.id.clock_mono_regular,
            R.id.clock_mono_medium, R.id.clock_mono_bold
        )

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
                    if (settings.transparentBackground) android.graphics.Color.TRANSPARENT
                    else settings.backgroundColor,
                    settings.cornerRadius * density
                )
            )

            val selectedClock = clockId(settings.fontFamily, settings.fontWeight)
            clockIds.forEach { id ->
                views.setViewVisibility(id, if (id == selectedClock) View.VISIBLE else View.GONE)
            }
            val textSize = if (settings.autoSize) {
                calculateTextSizeSp(
                    widthDp,
                    heightDp,
                    density,
                    settings.fontFamily,
                    settings.fontWeight
                )
            } else {
                FIXED_TEXT_SIZE_SP
            }
            views.setTextViewTextSize(selectedClock, TypedValue.COMPLEX_UNIT_SP, textSize)
            views.setTextColor(selectedClock, settings.textColor)
            manager.updateAppWidget(appWidgetId, views)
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
            weight: String
        ): Float {
            val availableWidth = (widthDp - CONTENT_INSET_DP * 2) * density
            val availableHeight = (heightDp - CONTENT_INSET_DP * 2) * density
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
            val familyIndex = when (family) {
                ClockSettings.FONT_SERIF -> 1
                ClockSettings.FONT_MONO -> 2
                else -> 0
            }
            val weightIndex = when (weight) {
                ClockSettings.WEIGHT_REGULAR -> 1
                ClockSettings.WEIGHT_MEDIUM -> 2
                ClockSettings.WEIGHT_BOLD -> 3
                else -> 0
            }
            return clockIds[familyIndex * WEIGHTS_PER_FAMILY + weightIndex]
        }

        private fun typefaceFor(family: String, weight: String): Typeface {
            if (family != ClockSettings.FONT_SANS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val weightValue = when (weight) {
                    ClockSettings.WEIGHT_LIGHT -> 300
                    ClockSettings.WEIGHT_MEDIUM -> 500
                    ClockSettings.WEIGHT_BOLD -> 700
                    else -> 400
                }
                val familyName = if (family == ClockSettings.FONT_SERIF) "serif" else "monospace"
                return Typeface.create(Typeface.create(familyName, Typeface.NORMAL), weightValue, false)
            }
            val typefaceFamily = when {
                family == ClockSettings.FONT_SERIF -> "serif"
                family == ClockSettings.FONT_MONO -> "monospace"
                weight == ClockSettings.WEIGHT_LIGHT -> "sans-serif-light"
                weight == ClockSettings.WEIGHT_MEDIUM -> "sans-serif-medium"
                else -> "sans-serif"
            }
            val typefaceStyle = if (
                weight == ClockSettings.WEIGHT_BOLD &&
                family != ClockSettings.FONT_SANS
            ) {
                Typeface.BOLD
            } else {
                Typeface.NORMAL
            }
            return Typeface.create(typefaceFamily, typefaceStyle)
        }

        private const val DEFAULT_WIDTH_DP = 250
        private const val DEFAULT_HEIGHT_DP = 110
        private const val CONTENT_INSET_DP = 4
        private const val FIXED_TEXT_SIZE_SP = 56f
        private const val MIN_TEXT_SIZE_SP = 8f
        private const val MAX_TEXT_SIZE_SP = 180f
        private const val SAMPLE_TIME = "88:88"
        private const val WEIGHTS_PER_FAMILY = 4
    }
}
