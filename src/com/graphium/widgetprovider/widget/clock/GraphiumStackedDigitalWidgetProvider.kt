package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumStackedDigitalWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_stacked_digital
    override val observesNextAlarm: Boolean = true
    override val defaultWidthDp: Float = 168f
    override val defaultHeightDp: Float = 198f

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

        val padH = (widthDp * 0.035f).coerceIn(3f, 10f)
        val padV = (heightDp * 0.025f).coerceIn(2f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        // Keep date & alarm visible even on compact sizes; only hide at tiny 1x1 dimensions.
        val showDate = heightDp >= 66f && widthDp >= 66f
        val showAlarm = heightDp >= 82f && widthDp >= 78f
        views.setViewVisibility(R.id.clock_date, if (showDate) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.clock_alarm_container, if (showAlarm) View.VISIBLE else View.GONE)

        val heightFactor = when {
            showDate && showAlarm -> 0.34f
            showDate -> 0.41f
            else -> 0.48f
        }
        val digitSp = min(widthDp * 0.50f, heightDp * heightFactor).coerceIn(24f, 110f)
        setTextSizeSp(views, R.id.clock_hours, digitSp)
        setTextSizeSp(views, R.id.clock_minutes, digitSp)
        setTextSizeSp(views, R.id.clock_date, (digitSp * 0.28f).coerceIn(11f, 24f))
        setTextSizeSp(views, R.id.clock_next_alarm, (digitSp * 0.25f).coerceIn(10.5f, 22f))
    }
}
