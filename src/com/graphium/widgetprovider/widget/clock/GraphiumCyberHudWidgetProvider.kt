package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumCyberHudWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_cyber_hud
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
        val label = if (nextAlarm != null) {
            context.getString(R.string.hud_alarm_prefix, nextAlarm)
        } else {
            context.getString(R.string.hud_alarm_standby)
        }
        views.setTextViewText(R.id.hud_next_alarm, label)

        val padH = (widthDp * 0.032f).coerceIn(6f, 12f)
        val padV = (heightDp * 0.03f).coerceIn(3f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showHeader = heightDp >= 66f && widthDp >= 125f
        val showAlarm = heightDp >= 82f && widthDp >= 125f
        val showSeconds = widthDp >= 135f
        views.setViewVisibility(R.id.hud_header, if (showHeader) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.hud_alarm_pill, if (showAlarm) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.hud_seconds, if (showSeconds) View.VISIBLE else View.GONE)

        val heightFactor = when {
            showHeader && showAlarm -> 0.38f
            showHeader -> 0.48f
            else -> 0.62f
        }
        val timeSp = min(widthDp * 0.185f, heightDp * heightFactor).coerceIn(24f, 88f)
        setTextSizeSp(views, R.id.hud_time, timeSp)
        setTextSizeSp(views, R.id.hud_seconds, (timeSp * 0.54f).coerceIn(14f, 44f))
        setTextSizeSp(views, R.id.hud_ampm, (timeSp * 0.28f).coerceIn(11f, 20f))
        val metaSp = (timeSp * 0.27f).coerceIn(11f, 18f)
        setTextSizeSp(views, R.id.hud_header_title, metaSp)
        setTextSizeSp(views, R.id.hud_date, metaSp)
        setTextSizeSp(views, R.id.hud_next_alarm, metaSp)
    }
}
