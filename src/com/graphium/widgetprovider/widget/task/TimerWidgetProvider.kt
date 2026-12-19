package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class TimerWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_timer
    override val kind: TaskWidgetKind = TaskWidgetKind.TIMER

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.timer_preset_val_1,
        R.id.timer_preset_val_2,
        R.id.timer_preset_val_3,
    )

    override val subtitleViewIds: IntArray = intArrayOf(
        R.id.task_widget_subtitle,
        R.id.timer_preset_sub_1,
        R.id.timer_preset_sub_2,
        R.id.timer_preset_sub_3,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.timer_preset_1,
        R.id.timer_preset_2,
        R.id.timer_preset_3,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val label = TaskWidgetPrefs.getString(context, appWidgetId, "timer_label", "Focus Timer")
        val skipUi = TaskWidgetPrefs.getBoolean(context, appWidgetId, "timer_skip_ui", true)
        val presets = intArrayOf(
            TaskWidgetPrefs.getInt(context, appWidgetId, "timer_m1", 5).coerceIn(1, 240),
            TaskWidgetPrefs.getInt(context, appWidgetId, "timer_m2", 15).coerceIn(1, 240),
            TaskWidgetPrefs.getInt(context, appWidgetId, "timer_m3", 25).coerceIn(1, 240),
        )

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, "$label · 1-tap start")

        views.setOnClickPendingIntent(
            R.id.timer_header,
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 1,
                WidgetIntentHelper.showTimersIntent(context),
            ),
        )

        val tileIds = intArrayOf(R.id.timer_preset_1, R.id.timer_preset_2, R.id.timer_preset_3)
        val valIds = intArrayOf(R.id.timer_preset_val_1, R.id.timer_preset_val_2, R.id.timer_preset_val_3)

        for (i in 0 until 3) {
            val mins = presets[i]
            views.setTextViewText(valIds[i], "${mins}m")
            views.setOnClickPendingIntent(
                tileIds[i],
                WidgetIntentHelper.activityPendingIntent(
                    context,
                    appWidgetId * 31 + 10 + i,
                    WidgetIntentHelper.startTimerIntent(mins * 60, "$label (${mins}m)", skipUi),
                ),
            )
        }

        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
