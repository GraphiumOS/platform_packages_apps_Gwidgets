package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumGlassHorizonWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_glass_horizon
    override val observesNextAlarm: Boolean = true
    override val defaultWidthDp: Float = 280f
    override val defaultHeightDp: Float = 82f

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

        val padH = (widthDp * 0.032f).coerceIn(6f, 12f)
        val padV = (heightDp * 0.04f).coerceIn(2f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showMeta = widthDp >= 145f
        val showAlarm = showMeta && heightDp >= 48f
        views.setViewVisibility(R.id.glass_meta_column, if (showMeta) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.glass_alarm_pill, if (showAlarm) View.VISIBLE else View.GONE)

        val widthFactor = if (showMeta) 0.17f else 0.27f
        val digitSp = min(widthDp * widthFactor, heightDp * 0.60f).coerceIn(24f, 92f)
        setTextSizeSp(views, R.id.glass_hours, digitSp)
        setTextSizeSp(views, R.id.glass_colon, digitSp * 0.90f)
        setTextSizeSp(views, R.id.glass_minutes, digitSp)
        setTextSizeSp(views, R.id.glass_date, (digitSp * 0.31f).coerceIn(11.5f, 22f))
        setTextSizeSp(views, R.id.clock_next_alarm, (digitSp * 0.27f).coerceIn(10.5f, 19f))
    }
}
