package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumSplitFlapWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_split_flap
    override val defaultWidthDp: Float = 280f
    override val defaultHeightDp: Float = 152f

    override fun bindWidgetViews(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ) {
        val padH = (widthDp * 0.025f).coerceIn(4f, 10f)
        val padV = (heightDp * 0.03f).coerceIn(3f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showHeader = heightDp >= 74f && widthDp >= 130f
        views.setViewVisibility(R.id.split_flap_header, if (showHeader) View.VISIBLE else View.GONE)

        val tileHeightDp = (if (showHeader) heightDp * 0.66f else heightDp * 0.84f).coerceIn(48f, 220f)
        setViewSizeDp(views, R.id.split_flap_tile_hours, heightDp = tileHeightDp)
        setViewSizeDp(views, R.id.split_flap_tile_minutes, heightDp = tileHeightDp)

        val digitSp = min(widthDp * 0.205f, tileHeightDp * 0.64f).coerceIn(26f, 100f)
        setTextSizeSp(views, R.id.split_flap_hours, digitSp)
        setTextSizeSp(views, R.id.split_flap_minutes, digitSp)
        setTextSizeSp(views, R.id.split_flap_colon, (digitSp * 0.62f).coerceIn(18f, 58f))
        setTextSizeSp(views, R.id.split_flap_date, (digitSp * 0.27f).coerceIn(11f, 20f))
        setTextSizeSp(views, R.id.split_flap_seconds, (digitSp * 0.27f).coerceIn(11f, 20f))
        setTextSizeSp(views, R.id.split_flap_ampm, (digitSp * 0.24f).coerceIn(10.5f, 18f))
    }
}
