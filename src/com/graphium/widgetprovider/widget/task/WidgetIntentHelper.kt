package com.graphium.widgetprovider.widget.task

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings

/**
 * Safe PendingIntent & Intent factories connecting every Graphium task widget to
 * GraphiumOS apps (Gnotes, Gdialer, Gcontacts, Gmessages, Gclock, Gmusicplayer,
 * Gcalculator, AutomationApp) and Android system actions, with clean fallbacks.
 */
object WidgetIntentHelper {

    private const val IMMUTABLE = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    fun activityPendingIntent(context: Context, requestCode: Int, intent: Intent): PendingIntent {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(context, requestCode, intent, IMMUTABLE)
    }

    fun broadcastPendingIntent(context: Context, requestCode: Int, intent: Intent): PendingIntent {
        return PendingIntent.getBroadcast(context, requestCode, intent, IMMUTABLE)
    }

    fun configPendingIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, TaskWidgetConfigActivity::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse("graphium-widget://config/$appWidgetId")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        return PendingIntent.getActivity(context, appWidgetId * 31 + 99, intent, IMMUTABLE)
    }

    fun launchAppOrFallback(context: Context, packageName: String, fallback: Intent): Intent {
        if (packageName.isNotBlank()) {
            context.packageManager.getLaunchIntentForPackage(packageName)?.let { return it }
        }
        return fallback
    }

    fun componentOrAppFallback(
        context: Context,
        packageName: String,
        className: String,
        fallback: Intent,
    ): Intent {
        val explicit = Intent().setComponent(ComponentName(packageName, className))
        val canResolve = runCatching {
            context.packageManager.resolveActivity(explicit, 0) != null
        }.getOrDefault(false)
        return if (canResolve) explicit else launchAppOrFallback(context, packageName, fallback)
    }

    fun connectivityIntent(slotKey: String): Intent = when (slotKey) {
        "wifi" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        "bluetooth" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
        "mobile_data" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
        }
        "hotspot" -> Intent(Settings.ACTION_WIRELESS_SETTINGS)
        "airplane" -> Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
        "nfc" -> Intent(Settings.ACTION_NFC_SETTINGS)
        "vpn" -> Intent(Settings.ACTION_VPN_SETTINGS)
        "battery" -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
        else -> Intent(Settings.ACTION_SETTINGS)
    }

    fun notesIntent(context: Context): Intent =
        launchAppOrFallback(context, "com.graphium.notes", Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))

    fun dialerIntent(context: Context, phoneNumber: String = ""): Intent {
        val trimmed = phoneNumber.trim()
        return if (trimmed.isNotEmpty()) {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(trimmed)}"))
        } else {
            launchAppOrFallback(context, "com.graphium.dialer", Intent(Intent.ACTION_DIAL))
        }
    }

    fun contactsIntent(context: Context): Intent =
        launchAppOrFallback(
            context,
            "com.graphium.contacts",
            Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI),
        )

    fun smsIntent(context: Context, phoneNumber: String = "", body: String = ""): Intent {
        val trimmed = phoneNumber.trim()
        return if (trimmed.isNotEmpty() || body.isNotBlank()) {
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(trimmed)}")).apply {
                if (body.isNotBlank()) putExtra("sms_body", body)
            }
        } else {
            launchAppOrFallback(
                context,
                "com.graphium.messages",
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING),
            )
        }
    }

    fun showAlarmsIntent(context: Context): Intent =
        Intent(AlarmClock.ACTION_SHOW_ALARMS).takeIf {
            runCatching { context.packageManager.resolveActivity(it, 0) != null }.getOrDefault(false)
        } ?: launchAppOrFallback(context, "com.graphium.clock", Intent(AlarmClock.ACTION_SHOW_ALARMS))

    fun setAlarmIntent(hour: Int, minute: Int, label: String): Intent =
        Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
            putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
            if (label.isNotBlank()) putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        }

    fun showTimersIntent(context: Context): Intent =
        Intent(AlarmClock.ACTION_SHOW_TIMERS).takeIf {
            runCatching { context.packageManager.resolveActivity(it, 0) != null }.getOrDefault(false)
        } ?: launchAppOrFallback(context, "com.graphium.clock", Intent(AlarmClock.ACTION_SHOW_TIMERS))

    fun startTimerIntent(seconds: Int, label: String, skipUi: Boolean): Intent =
        Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds.coerceAtLeast(10))
            if (label.isNotBlank()) putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, skipUi)
        }

    fun clockAppIntent(context: Context): Intent =
        launchAppOrFallback(context, "com.graphium.clock", Intent(AlarmClock.ACTION_SHOW_ALARMS))

    fun mediaAppIntent(context: Context, preferredPkg: String): Intent {
        val fallback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
        if (preferredPkg.isNotBlank()) {
            return launchAppOrFallback(context, preferredPkg, fallback)
        }
        return launchAppOrFallback(context, "com.graphium.musicplayer", fallback)
    }

    fun calculatorIntent(context: Context, openConverter: Boolean): Intent {
        val fallback = launchAppOrFallback(
            context,
            "com.graphium.calculator",
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR),
        )
        return if (openConverter) {
            componentOrAppFallback(
                context,
                "com.graphium.calculator",
                "com.graphium.calculator.ConverterActivity",
                fallback,
            )
        } else {
            componentOrAppFallback(
                context,
                "com.graphium.calculator",
                "com.graphium.calculator.MainActivity",
                fallback,
            )
        }
    }

    fun automationListIntent(context: Context): Intent =
        componentOrAppFallback(
            context,
            "com.android.automation",
            "com.android.automation.AutomationRuleListActivity",
            Intent(Settings.ACTION_SETTINGS),
        )

    fun automationNewRuleIntent(context: Context): Intent =
        componentOrAppFallback(
            context,
            "com.android.automation",
            "com.android.automation.AutomationTypePickerActivity",
            automationListIntent(context),
        )
}
