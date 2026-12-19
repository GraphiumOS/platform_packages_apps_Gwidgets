package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class ConnectivityWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_connectivity
    override val kind: TaskWidgetKind = TaskWidgetKind.CONNECTIVITY

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.conn_label_1,
        R.id.conn_label_2,
        R.id.conn_label_3,
        R.id.conn_label_4,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.conn_tile_1,
        R.id.conn_tile_2,
        R.id.conn_tile_3,
        R.id.conn_tile_4,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, "Tap a tile or hold to customize")

        views.setOnClickPendingIntent(
            R.id.conn_header,
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 1,
                Intent(Settings.ACTION_WIRELESS_SETTINGS),
            ),
        )
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)

        val tileIds = intArrayOf(R.id.conn_tile_1, R.id.conn_tile_2, R.id.conn_tile_3, R.id.conn_tile_4)
        val iconIds = intArrayOf(R.id.conn_icon_1, R.id.conn_icon_2, R.id.conn_icon_3, R.id.conn_icon_4)
        val labelIds = intArrayOf(R.id.conn_label_1, R.id.conn_label_2, R.id.conn_label_3, R.id.conn_label_4)
        val defaults = arrayOf("wifi", "bluetooth", "mobile_data", "hotspot")

        for (i in 0 until 4) {
            val slotKey = TaskWidgetPrefs.getString(context, appWidgetId, "slot_${i + 1}", defaults[i])
            val label = TaskWidgetPrefs.connectivityOptions.firstOrNull { it.key == slotKey }?.label ?: defaults[i]
            views.setTextViewText(labelIds[i], label)
            views.setImageViewResource(iconIds[i], iconForSlot(slotKey))
            views.setOnClickPendingIntent(
                tileIds[i],
                WidgetIntentHelper.activityPendingIntent(
                    context,
                    appWidgetId * 31 + 10 + i,
                    WidgetIntentHelper.connectivityIntent(slotKey),
                ),
            )
        }
    }

    private fun iconForSlot(slotKey: String): Int = when (slotKey) {
        "wifi" -> R.drawable.ic_task_wifi
        "bluetooth" -> R.drawable.ic_task_bluetooth
        "mobile_data" -> R.drawable.ic_task_signal
        "hotspot" -> R.drawable.ic_task_hotspot
        "airplane" -> R.drawable.ic_task_airplane
        "nfc" -> R.drawable.ic_task_signal
        "vpn" -> R.drawable.ic_task_wifi
        "battery" -> R.drawable.ic_spark
        else -> R.drawable.ic_task_wifi
    }
}
