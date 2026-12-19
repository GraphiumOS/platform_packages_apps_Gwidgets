package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R
import java.util.Locale

class ContactsWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_contacts
    override val kind: TaskWidgetKind = TaskWidgetKind.CONTACTS

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.contact_sms_label,
        R.id.contact_open_label,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.contact_btn_sms,
        R.id.contact_btn_open,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val contactName = TaskWidgetPrefs.getString(context, appWidgetId, "contact_name", "Favorite Contact")
        val phone = TaskWidgetPrefs.getRawString(context, appWidgetId, "contact_phone", "").trim()
        val note = TaskWidgetPrefs.getString(context, appWidgetId, "contact_note", "Tap to Call or Message")

        views.setTextViewText(R.id.task_widget_title, contactName)
        views.setTextViewText(R.id.task_widget_subtitle, if (phone.isNotEmpty()) "$note · $phone" else note)
        views.setTextViewText(R.id.contact_avatar_text, initialsOf(contactName))

        val contactsPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.contactsIntent(context),
        )
        val callPi = if (phone.isNotEmpty()) {
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 2,
                WidgetIntentHelper.dialerIntent(context, phone),
            )
        } else {
            WidgetIntentHelper.configPendingIntent(context, appWidgetId)
        }
        val smsPi = if (phone.isNotEmpty()) {
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 3,
                WidgetIntentHelper.smsIntent(context, phone),
            )
        } else {
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 3,
                WidgetIntentHelper.smsIntent(context),
            )
        }

        views.setOnClickPendingIntent(R.id.contact_header, contactsPi)
        views.setOnClickPendingIntent(R.id.contact_btn_call, callPi)
        views.setOnClickPendingIntent(R.id.contact_btn_sms, smsPi)
        views.setOnClickPendingIntent(R.id.contact_btn_open, contactsPi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }

    private fun initialsOf(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
        }
    }
}
