package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumKineticDualWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_kinetic_dual
    override val observesNextAlarm: Boolean = true
    override val defaultWidthDp: Float = 280f
    override val defaultHeightDp: Float = 152f

    override fun bindWidgetViews(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ) {
        val nextAlarm = formatNextAlarmOrNull(context)
            ?: context.getString(R.string.stacked_no_alarm)
        views.setTextViewText(R.id.clock_next_alarm, nextAlarm)

        val padH = (widthDp * 0.028f).coerceIn(5f, 10f)
        val padV = (heightDp * 0.03f).coerceIn(3f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showAnalog = widthDp >= 155f && heightDp >= 64f
        val showDate = heightDp >= 64f
        val showAlarm = heightDp >= 78f && widthDp >= 120f
        views.setViewVisibility(R.id.kinetic_analog_clock, if (showAnalog) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.kinetic_date, if (showDate) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.kinetic_alarm_pill, if (showAlarm) View.VISIBLE else View.GONE)

        if (showAnalog) {
            val analogSizeDp = min(heightDp - 12f, widthDp * 0.40f).coerceIn(52f, 240f)
            setViewSizeDp(views, R.id.kinetic_analog_clock, widthDp = analogSizeDp, heightDp = analogSizeDp)
        }

        val widthFactor = if (showAnalog) 0.145f else 0.24f
        val timeSp = min(widthDp * widthFactor, heightDp * 0.34f).coerceIn(22f, 70f)
        setTextSizeSp(views, R.id.kinetic_time, timeSp)
        setTextSizeSp(views, R.id.kinetic_seconds, (timeSp * 0.44f).coerceIn(12f, 30f))
        val metaSp = (timeSp * 0.36f).coerceIn(11f, 20f)
        setTextSizeSp(views, R.id.kinetic_date, metaSp)
        setTextSizeSp(views, R.id.clock_next_alarm, metaSp)
    }
}
