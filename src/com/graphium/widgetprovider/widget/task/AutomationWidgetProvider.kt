package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class AutomationWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_automation
    override val kind: TaskWidgetKind = TaskWidgetKind.AUTOMATION

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.auto_rules_label,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.auto_btn_rules,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val routine = TaskWidgetPrefs.getString(context, appWidgetId, "auto_routine", "Smart Automations")
        val trigger = TaskWidgetPrefs.getString(context, appWidgetId, "auto_trigger", "Manage triggers & create rules")

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.auto_rules_label, routine)
        views.setTextViewText(R.id.task_widget_subtitle, trigger)

        val rulesPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.automationListIntent(context),
        )
        val newRulePi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 2,
            WidgetIntentHelper.automationNewRuleIntent(context),
        )

        views.setOnClickPendingIntent(R.id.auto_header, rulesPi)
        views.setOnClickPendingIntent(R.id.auto_btn_rules, rulesPi)
        views.setOnClickPendingIntent(R.id.auto_btn_new, newRulePi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
