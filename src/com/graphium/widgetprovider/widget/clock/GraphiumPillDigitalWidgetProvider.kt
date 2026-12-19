package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumPillDigitalWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_pill_digital
    override val defaultWidthDp: Float = 280f
    override val defaultHeightDp: Float = 82f

    override fun bindWidgetViews(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ) {
        val padH = (widthDp * 0.04f).coerceIn(6f, 14f)
        val padV = (heightDp * 0.04f).coerceIn(2f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showDate = widthDp >= 145f
        views.setViewVisibility(R.id.clock_date, if (showDate) View.VISIBLE else View.GONE)

        val widthFactor = if (showDate) 0.175f else 0.27f
        val timeSp = min(widthDp * widthFactor, heightDp * 0.62f).coerceIn(24f, 88f)
        setTextSizeSp(views, R.id.clock_time, timeSp)
        setTextSizeSp(views, R.id.clock_ampm, (timeSp * 0.34f).coerceIn(11f, 24f))
        setTextSizeSp(views, R.id.clock_date, (timeSp * 0.34f).coerceIn(11.5f, 24f))
    }
}
