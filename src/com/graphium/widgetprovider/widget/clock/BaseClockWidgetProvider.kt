package com.graphium.widgetprovider.widget.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.util.SizeF
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.core.os.BundleCompat
import com.graphium.widgetprovider.MainActivity
import com.graphium.widgetprovider.R

/**
 * Shared base class for all Graphium clock widgets.
 * Supports responsive home-screen resizing across all launchers (using API 31+ size-mapped
 * RemoteViews and onAppWidgetOptionsChanged fallback on API 24-30), native zero-battery-drain
 * AnalogClock/TextClock ticking, live next-alarm syncing, and tap-to-open-Clock-app actions.
 */
abstract class BaseClockWidgetProvider : AppWidgetProvider() {

    @get:LayoutRes
    protected abstract val layoutResId: Int

    protected open val observesNextAlarm: Boolean = false
    protected open val defaultWidthDp: Float = 180f
    protected open val defaultHeightDp: Float = 180f

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return

        val shouldRefresh = action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            (observesNextAlarm && (
                action == AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED ||
                    action == Intent.ACTION_TIME_CHANGED ||
                    action == Intent.ACTION_TIMEZONE_CHANGED ||
                    action == Intent.ACTION_LOCALE_CHANGED ||
                    action == Intent.ACTION_DATE_CHANGED
                ))

        if (shouldRefresh) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, javaClass)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds.isNotEmpty()) {
                onUpdate(context, appWidgetManager, appWidgetIds)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    protected open fun bindWidgetViews(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ) {
        // Subclasses bind dynamic content and responsive sizing here.
    }

    protected fun setTextSizeSp(views: RemoteViews, @IdRes viewId: Int, sizeSp: Float) {
        views.setTextViewTextSize(viewId, TypedValue.COMPLEX_UNIT_SP, sizeSp)
    }

    protected fun setPaddingDp(
        context: Context,
        views: RemoteViews,
        @IdRes viewId: Int,
        horizontalDp: Float,
        verticalDp: Float,
    ) {
        val density = context.resources.displayMetrics.density
        val hPx = (horizontalDp * density).toInt()
        val vPx = (verticalDp * density).toInt()
        views.setViewPadding(viewId, hPx, vPx, hPx, vPx)
    }

    protected fun setViewSizeDp(
        views: RemoteViews,
        @IdRes viewId: Int,
        widthDp: Float? = null,
        heightDp: Float? = null,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (widthDp != null) {
                views.setViewLayoutWidth(viewId, widthDp, TypedValue.COMPLEX_UNIT_DIP)
            }
            if (heightDp != null) {
                views.setViewLayoutHeight(viewId, heightDp, TypedValue.COMPLEX_UNIT_DIP)
            }
        }
    }

    protected fun formatNextAlarmOrNull(context: Context): String? {
        return ClockAlarmHelper.getNextAlarmOrNull(context)
    }

    fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        providedOptions: Bundle? = null,
    ) {
        val options = providedOptions ?: appWidgetManager.getAppWidgetOptions(appWidgetId)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sizes = BundleCompat.getParcelableArrayList(
                options,
                AppWidgetManager.OPTION_APPWIDGET_SIZES,
                SizeF::class.java
            )
            if (!sizes.isNullOrEmpty()) {
                val sizeMapping = sizes.associateWith { size ->
                    buildRemoteViewsForSize(context, appWidgetId, size.width, size.height)
                }
                appWidgetManager.updateAppWidget(appWidgetId, RemoteViews(sizeMapping))
                return
            }
        }

        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val widthDp = if (minWidth > 0) minWidth.toFloat() else defaultWidthDp
        val heightDp = if (minHeight > 0) minHeight.toFloat() else defaultHeightDp

        val views = buildRemoteViewsForSize(context, appWidgetId, widthDp, heightDp)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun buildRemoteViewsForSize(
        context: Context,
        appWidgetId: Int,
        widthDp: Float,
        heightDp: Float,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, layoutResId)
        views.setOnClickPendingIntent(
            R.id.widget_root,
            createClockClickPendingIntent(context, appWidgetId)
        )
        bindWidgetViews(context, views, appWidgetId, widthDp, heightDp)
        return views
    }

    private fun createClockClickPendingIntent(context: Context, appWidgetId: Int): PendingIntent {
        val alarmIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val launchIntent = if (alarmIntent.resolveActivity(context.packageManager) != null) {
            alarmIntent
        } else {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }
        return PendingIntent.getActivity(
            context,
            appWidgetId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
