package com.graphium.widgetprovider.widget.task

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.KeyEvent
import android.widget.RemoteViews
import com.graphium.widgetprovider.R

class MediaWidgetProvider : BaseTaskWidgetProvider() {

    companion object {
        const val ACTION_MEDIA_PREV = "com.graphium.widgetprovider.ACTION_MEDIA_PREV"
        const val ACTION_MEDIA_PLAY_PAUSE = "com.graphium.widgetprovider.ACTION_MEDIA_PLAY_PAUSE"
        const val ACTION_MEDIA_NEXT = "com.graphium.widgetprovider.ACTION_MEDIA_NEXT"
    }

    override val layoutResId: Int = R.layout.widget_graphium_media
    override val kind: TaskWidgetKind = TaskWidgetKind.MEDIA

    override val innerTileIds: IntArray = intArrayOf(
        R.id.media_btn_prev,
        R.id.media_btn_next,
    )

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val keyCode = when (intent.action) {
            ACTION_MEDIA_PREV -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            ACTION_MEDIA_PLAY_PAUSE -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            ACTION_MEDIA_NEXT -> KeyEvent.KEYCODE_MEDIA_NEXT
            else -> return
        }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    override fun bindWidget(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        style: WidgetVisualStyle,
    ) {
        val title = TaskWidgetPrefs.getString(context, appWidgetId, "title", kind.defaultTitle)
        val pkg = TaskWidgetPrefs.getRawString(context, appWidgetId, "media_pkg", "com.graphium.musicplayer")
        val sub = TaskWidgetPrefs.getString(context, appWidgetId, "media_sub", "Tap controls or open player")

        views.setTextViewText(R.id.task_widget_title, title)
        views.setTextViewText(R.id.task_widget_subtitle, sub)

        views.setOnClickPendingIntent(
            R.id.media_header,
            WidgetIntentHelper.activityPendingIntent(
                context,
                appWidgetId * 31 + 1,
                WidgetIntentHelper.mediaAppIntent(context, pkg),
            ),
        )

        views.setOnClickPendingIntent(
            R.id.media_btn_prev,
            mediaKeyPendingIntent(context, appWidgetId, ACTION_MEDIA_PREV, 2),
        )
        views.setOnClickPendingIntent(
            R.id.media_btn_play_pause,
            mediaKeyPendingIntent(context, appWidgetId, ACTION_MEDIA_PLAY_PAUSE, 3),
        )
        views.setOnClickPendingIntent(
            R.id.media_btn_next,
            mediaKeyPendingIntent(context, appWidgetId, ACTION_MEDIA_NEXT, 4),
        )
        bindSettingsCorner(context, views, appWidgetId, R.id.task_widget_settings)
    }

    private fun mediaKeyPendingIntent(
        context: Context,
        appWidgetId: Int,
        actionName: String,
        offset: Int,
    ) = WidgetIntentHelper.broadcastPendingIntent(
        context,
        appWidgetId * 31 + offset,
        Intent(context, MediaWidgetProvider::class.java).apply {
            action = actionName
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        },
    )
}
