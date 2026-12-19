package com.graphium.widgetprovider.widget.task

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.core.content.ContextCompat
import com.graphium.widgetprovider.R

/**
 * Shared base provider for all Graphium task widgets (Connectivity, Notes, Call,
 * Contacts, SMS, Alarm, Timer, Stopwatch, Media, Calculator, Automation).
 *
 * Provides per-widget visual theme application (Material You / Cyber HUD / Frosted Glass),
 * automatic preference cleanup on delete, and clean single-widget refresh.
 */
abstract class BaseTaskWidgetProvider : AppWidgetProvider() {

    @get:LayoutRes
    protected abstract val layoutResId: Int

    abstract val kind: TaskWidgetKind

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { TaskWidgetPrefs.clearWidget(context, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            intent.action == Intent.ACTION_LOCALE_CHANGED
        ) {
            refreshAll(context)
        }
    }

    fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutResId)
        val style = TaskWidgetPrefs.getStyle(context, appWidgetId)
        applyBaseTheme(context, views, style)
        bindWidget(context, views, appWidgetId, style)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, javaClass))
        if (ids.isNotEmpty()) {
            onUpdate(context, mgr, ids)
        }
    }

    protected abstract fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    )

    protected open val rootViewId: Int get() = R.id.task_widget_root
    protected open val titleViewIds: IntArray get() = intArrayOf(R.id.task_widget_title)
    protected open val subtitleViewIds: IntArray get() = intArrayOf(R.id.task_widget_subtitle)
    protected open val innerTileIds: IntArray get() = intArrayOf()

    protected fun applyBaseTheme(context: Context, views: RemoteViews, style: WidgetVisualStyle) {
        val bgRes = when (style) {
            WidgetVisualStyle.MATERIAL_YOU -> R.drawable.bg_graphium_widget_card
            WidgetVisualStyle.CYBER_HUD -> R.drawable.bg_graphium_cyber_hud
            WidgetVisualStyle.FROSTED_GLASS -> R.drawable.bg_graphium_glass_card
        }
        val tileBgRes = when (style) {
            WidgetVisualStyle.MATERIAL_YOU -> R.drawable.bg_graphium_widget_inner_card
            WidgetVisualStyle.CYBER_HUD -> R.drawable.bg_graphium_hud_pill
            WidgetVisualStyle.FROSTED_GLASS -> R.drawable.bg_graphium_glass_pill
        }
        val primaryTextColor = ContextCompat.getColor(
            context,
            when (style) {
                WidgetVisualStyle.MATERIAL_YOU -> R.color.graphium_widget_on_surface
                WidgetVisualStyle.CYBER_HUD -> R.color.graphium_widget_hud_on_surface
                WidgetVisualStyle.FROSTED_GLASS -> R.color.graphium_widget_glass_text_primary
            },
        )
        val secondaryTextColor = ContextCompat.getColor(
            context,
            when (style) {
                WidgetVisualStyle.MATERIAL_YOU -> R.color.graphium_widget_on_surface_variant
                WidgetVisualStyle.CYBER_HUD -> R.color.graphium_widget_hud_accent
                WidgetVisualStyle.FROSTED_GLASS -> R.color.graphium_widget_glass_text_secondary
            },
        )

        views.setInt(rootViewId, "setBackgroundResource", bgRes)
        innerTileIds.forEach { id -> views.setInt(id, "setBackgroundResource", tileBgRes) }
        titleViewIds.forEach { id -> views.setTextColor(id, primaryTextColor) }
        subtitleViewIds.forEach { id -> views.setTextColor(id, secondaryTextColor) }
    }

    protected fun stylePrimaryTextColor(context: Context, style: WidgetVisualStyle): Int =
        ContextCompat.getColor(
            context,
            when (style) {
                WidgetVisualStyle.MATERIAL_YOU -> R.color.graphium_widget_on_surface
                WidgetVisualStyle.CYBER_HUD -> R.color.graphium_widget_hud_on_surface
                WidgetVisualStyle.FROSTED_GLASS -> R.color.graphium_widget_glass_text_primary
            },
        )

    protected fun styleAccentColor(context: Context, style: WidgetVisualStyle): Int =
        ContextCompat.getColor(
            context,
            when (style) {
                WidgetVisualStyle.MATERIAL_YOU -> R.color.graphium_widget_primary
                WidgetVisualStyle.CYBER_HUD -> R.color.graphium_widget_hud_accent
                WidgetVisualStyle.FROSTED_GLASS -> R.color.graphium_widget_glass_accent
            },
        )

    protected fun bindSettingsCorner(context: Context, views: RemoteViews, appWidgetId: Int, @IdRes settingsId: Int) {
        views.setOnClickPendingIntent(settingsId, WidgetIntentHelper.configPendingIntent(context, appWidgetId))
    }
}
