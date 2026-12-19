package com.graphium.widgetprovider.widget.task

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class StopwatchWidgetProvider : BaseTaskWidgetProvider() {

    companion object {
        const val ACTION_SW_TOGGLE = "com.graphium.widgetprovider.ACTION_SW_TOGGLE"
        const val ACTION_SW_RESET = "com.graphium.widgetprovider.ACTION_SW_RESET"
    }

    override val layoutResId: Int = R.layout.widget_graphium_stopwatch
    override val kind: TaskWidgetKind = TaskWidgetKind.STOPWATCH

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.stopwatch_chronometer,
        R.id.sw_btn_reset,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.sw_display_card,
        R.id.sw_btn_reset,
    )

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val now = SystemClock.elapsedRealtime()
        when (intent.action) {
            ACTION_SW_TOGGLE -> {
                val running = TaskWidgetPrefs.getBoolean(context, widgetId, "sw_running", false)
                val base = TaskWidgetPrefs.getLong(context, widgetId, "sw_base", now)
                val accum = TaskWidgetPrefs.getLong(context, widgetId, "sw_accum", 0L)
                if (running) {
                    val elapsed = (now - base).coerceAtLeast(0L)
                    TaskWidgetPrefs.edit(context, widgetId) {
                        putBoolean("sw_running", false)
                        putLong("sw_accum", elapsed)
                    }
                } else {
                    TaskWidgetPrefs.edit(context, widgetId) {
                        putBoolean("sw_running", true)
                        putLong("sw_base", now - accum.coerceAtLeast(0L))
                    }
                }
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
            }

            ACTION_SW_RESET -> {
                TaskWidgetPrefs.edit(context, widgetId) {
                    putBoolean("sw_running", false)
                    putLong("sw_base", now)
                    putLong("sw_accum", 0L)
                }
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
            }
        }
    }

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val sessionLabel = TaskWidgetPrefs.getString(context, appWidgetId, "sw_label", "Focus Sprint")
        val now = SystemClock.elapsedRealtime()
        var running = TaskWidgetPrefs.getBoolean(context, appWidgetId, "sw_running", false)
        var base = TaskWidgetPrefs.getLong(context, appWidgetId, "sw_base", now)
        val accum = TaskWidgetPrefs.getLong(context, appWidgetId, "sw_accum", 0L).coerceAtLeast(0L)

        // Recover cleanly after a device reboot where elapsedRealtime reset below saved base
        if (running && base > now) {
            running = false
            base = now
        }

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, sessionLabel)

        if (running) {
            views.setChronometer(R.id.stopwatch_chronometer, base, null, true)
            views.setTextViewText(R.id.sw_btn_toggle, "Pause")
        } else {
            views.setChronometer(R.id.stopwatch_chronometer, now - accum, null, false)
            views.setTextViewText(R.id.sw_btn_toggle, if (accum > 0L) "Resume" else "Start")
        }

        val clockPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.clockAppIntent(context),
        )
        val toggleIntent = Intent(context, StopwatchWidgetProvider::class.java).apply {
            action = ACTION_SW_TOGGLE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        val resetIntent = Intent(context, StopwatchWidgetProvider::class.java).apply {
            action = ACTION_SW_RESET
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }

        views.setOnClickPendingIntent(R.id.sw_header, clockPi)
        views.setOnClickPendingIntent(R.id.sw_display_card, clockPi)
        views.setOnClickPendingIntent(
            R.id.sw_btn_toggle,
            WidgetIntentHelper.broadcastPendingIntent(context, appWidgetId * 31 + 2, toggleIntent),
        )
        views.setOnClickPendingIntent(
            R.id.sw_btn_reset,
            WidgetIntentHelper.broadcastPendingIntent(context, appWidgetId * 31 + 3, resetIntent),
        )
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
