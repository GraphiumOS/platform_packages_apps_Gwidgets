package com.graphium.widgetprovider.widget.clock

import android.app.AlarmManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import com.graphium.widgetprovider.R
import com.graphium.widgetprovider.widget.task.AlarmWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reads the device's real next scheduled alarm and refreshes all active alarm-aware clock widgets.
 */
object ClockAlarmHelper {

    fun getNextAlarmOrNull(context: Context): String? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val nextAlarmClock = alarmManager?.nextAlarmClock
        if ((nextAlarmClock == null) || (nextAlarmClock.triggerTime <= 0L)) {
            return null
        }

        // Prefer the OS-formatted next alarm string first: system_server formats it using the
        // device's real local timezone and 12h/24h preference, even on privacy-hardened OSes
        // (e.g. GrapheneOS with "Use UTC time zone by default") where app processes see UTC.
        @Suppress("DEPRECATION")
        val systemFormatted = runCatching {
            Settings.System.getString(
                context.contentResolver,
                Settings.System.NEXT_ALARM_FORMATTED,
            )
        }.getOrNull()?.trim()

        if (!systemFormatted.isNullOrEmpty()) {
            return systemFormatted
        }

        val pattern = if (DateFormat.is24HourFormat(context)) {
            "EEE, HH:mm"
        } else {
            "EEE, hh:mm a"
        }
        Log.e("JITTU", "getNextAlarmOrNull: "+nextAlarmClock.triggerTime )
        return SimpleDateFormat(pattern, Locale.getDefault())
            .format(Date(nextAlarmClock.triggerTime))
    }

    fun getNextAlarmLabel(context: Context): String {
        return getNextAlarmOrNull(context) ?: context.getString(R.string.stacked_no_alarm)
    }

    fun getHudAlarmLabel(context: Context): String {
        val nextAlarm = getNextAlarmOrNull(context)
        return if (nextAlarm != null) {
            context.getString(R.string.hud_alarm_prefix, nextAlarm)
        } else {
            context.getString(R.string.hud_alarm_standby)
        }
    }

    fun refreshAllAlarmWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val providers: List<BaseClockWidgetProvider> = listOf(
            GraphiumStackedDigitalWidgetProvider(),
            GraphiumCapsuleDigitalWidgetProvider(),
            GraphiumCyberHudWidgetProvider(),
            GraphiumGlassHorizonWidgetProvider(),
            GraphiumKineticDualWidgetProvider(),
        )
        for (provider in providers) {
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, provider.javaClass))
            for (id in ids) {
                provider.updateWidget(context, appWidgetManager, id)
            }
        }
        AlarmWidgetProvider().refreshAll(context)
    }
}
