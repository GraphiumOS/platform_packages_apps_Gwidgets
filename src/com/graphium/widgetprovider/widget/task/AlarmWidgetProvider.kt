package com.graphium.widgetprovider.widget.task

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import com.graphium.widgetprovider.widget.clock.ClockAlarmHelper
import java.util.Locale

class AlarmWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_alarm
    override val kind: TaskWidgetKind = TaskWidgetKind.ALARM

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.alarm_next_time,
        R.id.alarm_btn_all,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.alarm_info_card,
        R.id.alarm_btn_all,
    )

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> refreshAll(context)
        }
    }

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val hour = TaskWidgetPrefs.getInt(context, appWidgetId, "alarm_hour", 7).coerceIn(0, 23)
        val minute = TaskWidgetPrefs.getInt(context, appWidgetId, "alarm_minute", 0).coerceIn(0, 59)
        val label = TaskWidgetPrefs.getString(context, appWidgetId, "alarm_label", "Morning Alarm")

        val nextAlarm = ClockAlarmHelper.getNextAlarmOrNull(context)
        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(
            R.id.alarm_next_time,
            nextAlarm ?: context.getString(R.string.stacked_no_alarm),
        )
        views.setTextViewText(
            R.id.task_widget_subtitle,
            if (nextAlarm != null) "Scheduled · Tap to manage" else "No active alarm · Tap + Quick",
        )
        val quickTimeStr = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        views.setTextViewText(R.id.alarm_btn_quick, "+ Quick $quickTimeStr")

        val showAlarmsPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.showAlarmsIntent(context),
        )
        val setAlarmPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 2,
            WidgetIntentHelper.setAlarmIntent(hour, minute, label),
        )

        views.setOnClickPendingIntent(R.id.alarm_header, showAlarmsPi)
        views.setOnClickPendingIntent(R.id.alarm_info_card, showAlarmsPi)
        views.setOnClickPendingIntent(R.id.alarm_btn_all, showAlarmsPi)
        views.setOnClickPendingIntent(R.id.alarm_btn_quick, setAlarmPi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
