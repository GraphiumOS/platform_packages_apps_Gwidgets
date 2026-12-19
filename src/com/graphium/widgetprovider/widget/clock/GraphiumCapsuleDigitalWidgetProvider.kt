package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumCapsuleDigitalWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_capsule_digital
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

        val padH = (widthDp * 0.035f).coerceIn(6f, 14f)
        val padV = (heightDp * 0.03f).coerceIn(2f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showDate = heightDp >= 62f
        val showAlarm = heightDp >= 78f && widthDp >= 105f
        views.setViewVisibility(R.id.clock_date, if (showDate) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.clock_alarm_container, if (showAlarm) View.VISIBLE else View.GONE)

        val heightFactor = when {
            showDate && showAlarm -> 0.43f
            showDate -> 0.54f
            else -> 0.66f
        }
        val digitSp = min(widthDp * 0.21f, heightDp * heightFactor).coerceIn(24f, 102f)
        setTextSizeSp(views, R.id.clock_hours, digitSp)
        setTextSizeSp(views, R.id.clock_colon, digitSp * 0.92f)
        setTextSizeSp(views, R.id.clock_minutes, digitSp)
        setTextSizeSp(views, R.id.clock_ampm, (digitSp * 0.30f).coerceIn(11f, 24f))
        setTextSizeSp(views, R.id.clock_date, (digitSp * 0.30f).coerceIn(11.5f, 24f))
        setTextSizeSp(views, R.id.clock_next_alarm, (digitSp * 0.27f).coerceIn(11f, 22f))
    }
}
