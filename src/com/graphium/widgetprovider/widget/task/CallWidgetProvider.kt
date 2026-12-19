package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class CallWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_call
    override val kind: TaskWidgetKind = TaskWidgetKind.CALL

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.call_speed_name_1,
        R.id.call_speed_name_2,
    )

    override val subtitleViewIds: IntArray = intArrayOf(
        R.id.task_widget_subtitle,
        R.id.call_speed_num_1,
        R.id.call_speed_num_2,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.call_speed_1,
        R.id.call_speed_2,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val n1 = TaskWidgetPrefs.getString(context, appWidgetId, "speed_name_1", "Home")
        val p1 = TaskWidgetPrefs.getRawString(context, appWidgetId, "speed_num_1", "").trim()
        val n2 = TaskWidgetPrefs.getString(context, appWidgetId, "speed_name_2", "Work")
        val p2 = TaskWidgetPrefs.getRawString(context, appWidgetId, "speed_num_2", "").trim()

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, "Speed dial & Phone")
        views.setTextViewText(R.id.call_speed_name_1, n1)
        views.setTextViewText(R.id.call_speed_num_1, p1.ifEmpty { "Tap to configure" })
        views.setTextViewText(R.id.call_speed_name_2, n2)
        views.setTextViewText(R.id.call_speed_num_2, p2.ifEmpty { "Tap to configure" })

        val dialerPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.dialerIntent(context),
        )
        views.setOnClickPendingIntent(R.id.call_header, dialerPi)
        views.setOnClickPendingIntent(R.id.call_dialer_btn, dialerPi)

        views.setOnClickPendingIntent(
            R.id.call_speed_1,
            if (p1.isNotEmpty()) {
                WidgetIntentHelper.activityPendingIntent(
                    context,
                    appWidgetId * 31 + 2,
                    WidgetIntentHelper.dialerIntent(context, p1),
                )
            } else {
                WidgetIntentHelper.configPendingIntent(context, appWidgetId)
            },
        )

        views.setOnClickPendingIntent(
            R.id.call_speed_2,
            if (p2.isNotEmpty()) {
                WidgetIntentHelper.activityPendingIntent(
                    context,
                    appWidgetId * 31 + 3,
                    WidgetIntentHelper.dialerIntent(context, p2),
                )
            } else {
                WidgetIntentHelper.configPendingIntent(context, appWidgetId)
            },
        )

        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
