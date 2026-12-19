package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class NotesWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_notes
    override val kind: TaskWidgetKind = TaskWidgetKind.NOTES

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.notes_body_text,
        R.id.notes_edit_btn,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.notes_body_card,
        R.id.notes_edit_btn,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val body = TaskWidgetPrefs.getRawString(
            context,
            appWidgetId,
            "note_body",
            "Tap to open Notes or long-press widget to edit your pinned note.",
        ).ifBlank { "Tap to open Notes or long-press widget to edit your pinned note." }
        val showActions = TaskWidgetPrefs.getBoolean(context, appWidgetId, "show_badge", true)

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, "Notes")
        views.setTextViewText(R.id.notes_body_text, body)
        views.setViewVisibility(R.id.notes_action_row, if (showActions) View.VISIBLE else View.GONE)

        val openNotesPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.notesIntent(context),
        )
        val editPi = WidgetIntentHelper.configPendingIntent(context, appWidgetId)

        views.setOnClickPendingIntent(R.id.notes_header, openNotesPi)
        views.setOnClickPendingIntent(R.id.notes_body_card, openNotesPi)
        views.setOnClickPendingIntent(R.id.notes_open_btn, openNotesPi)
        views.setOnClickPendingIntent(R.id.notes_edit_btn, editPi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
