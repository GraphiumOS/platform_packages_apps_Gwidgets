package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class CalculatorWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_calculator
    override val kind: TaskWidgetKind = TaskWidgetKind.CALCULATOR

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.calc_converter_glyph,
        R.id.calc_converter_label,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.calc_btn_converter,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val openConverter = TaskWidgetPrefs.getBoolean(context, appWidgetId, "calc_open_converter", false)
        val note = TaskWidgetPrefs.getString(context, appWidgetId, "calc_note", "Scientific · Unit Converter")

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, note)

        val standardPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.calculatorIntent(context, openConverter = false),
        )
        val converterPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 2,
            WidgetIntentHelper.calculatorIntent(context, openConverter = true),
        )

        views.setOnClickPendingIntent(R.id.calc_header, if (openConverter) converterPi else standardPi)
        views.setOnClickPendingIntent(R.id.calc_btn_standard, standardPi)
        views.setOnClickPendingIntent(R.id.calc_btn_converter, converterPi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
