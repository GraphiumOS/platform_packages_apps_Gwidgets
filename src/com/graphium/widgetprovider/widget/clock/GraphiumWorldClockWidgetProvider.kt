package com.graphium.widgetprovider.widget.clock

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import kotlin.math.min

class GraphiumWorldClockWidgetProvider : BaseClockWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_world_clock
    override val defaultWidthDp: Float = 280f
    override val defaultHeightDp: Float = 152f

    override fun bindWidgetViews(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ) {
        val (city1, city2) = WorldClockPrefs.loadCities(context, appWidgetId)
        views.setTextViewText(R.id.world_city_1_name, city1.displayName)
        views.setString(R.id.world_city_1_time, "setTimeZone", city1.timeZoneId)
        views.setTextViewText(R.id.world_city_2_name, city2.displayName)
        views.setString(R.id.world_city_2_time, "setTimeZone", city2.timeZoneId)

        val padH = (widthDp * 0.032f).coerceIn(6f, 12f)
        val padV = (heightDp * 0.03f).coerceIn(3f, 8f)
        setPaddingDp(context, views, R.id.widget_root, padH, padV)

        val showCities = heightDp >= 82f && widthDp >= 135f
        views.setViewVisibility(R.id.world_cities_row, if (showCities) View.VISIBLE else View.GONE)

        val localTimeSp = min(widthDp * 0.135f, heightDp * 0.28f).coerceIn(22f, 58f)
        val cityTimeSp = min(widthDp * 0.082f, heightDp * 0.18f).coerceIn(15f, 34f)
        val labelSp = (cityTimeSp * 0.68f).coerceIn(11f, 20f)

        setTextSizeSp(views, R.id.world_local_time, localTimeSp)
        setTextSizeSp(views, R.id.world_local_label, (labelSp * 0.90f).coerceIn(10.5f, 16f))
        setTextSizeSp(views, R.id.world_local_date, labelSp)
        setTextSizeSp(views, R.id.world_city_1_name, labelSp)
        setTextSizeSp(views, R.id.world_city_2_name, labelSp)
        setTextSizeSp(views, R.id.world_city_1_time, cityTimeSp)
        setTextSizeSp(views, R.id.world_city_2_time, cityTimeSp)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            WorldClockPrefs.deleteCities(context, appWidgetId)
        }
    }
}
