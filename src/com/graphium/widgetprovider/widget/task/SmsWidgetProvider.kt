package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class SmsWidgetProvider : BaseTaskWidgetProvider() {

    override val layoutResId: Int = R.layout.widget_graphium_sms
    override val kind: TaskWidgetKind = TaskWidgetKind.SMS

    override val titleViewIds: IntArray = intArrayOf(
        R.id.task_widget_title,
        R.id.sms_recipient_label,
        R.id.sms_btn_inbox,
    )

    override val innerTileIds: IntArray = intArrayOf(
        R.id.sms_quick_tile,
        R.id.sms_btn_inbox,
    )

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val recipient = TaskWidgetPrefs.getString(context, appWidgetId, "sms_name", "Quick Text")
        val phone = TaskWidgetPrefs.getRawString(context, appWidgetId, "sms_num", "").trim()
        val draft = TaskWidgetPrefs.getString(context, appWidgetId, "sms_draft", "On my way!")

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(
            R.id.sms_recipient_label,
            if (phone.isNotEmpty()) "Send to $recipient ($phone)" else "Send to $recipient",
        )
        views.setTextViewText(R.id.task_widget_subtitle, "“$draft”")

        val inboxPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 1,
            WidgetIntentHelper.smsIntent(context),
        )
        val composePi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 2,
            WidgetIntentHelper.componentOrAppFallback(
                context,
                "com.graphium.messages",
                "com.graphium.messages.ComposeSmsActivity",
                android.content.Intent(
                    android.content.Intent.ACTION_SENDTO,
                    android.net.Uri.parse("smsto:"),
                ),
            ),
        )
        val quickSendPi = WidgetIntentHelper.activityPendingIntent(
            context,
            appWidgetId * 31 + 3,
            WidgetIntentHelper.smsIntent(context, phone, draft),
        )

        views.setOnClickPendingIntent(R.id.sms_header, inboxPi)
        views.setOnClickPendingIntent(R.id.sms_quick_tile, quickSendPi)
        views.setOnClickPendingIntent(R.id.sms_btn_compose, composePi)
        views.setOnClickPendingIntent(R.id.sms_btn_inbox, inboxPi)
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }
}
