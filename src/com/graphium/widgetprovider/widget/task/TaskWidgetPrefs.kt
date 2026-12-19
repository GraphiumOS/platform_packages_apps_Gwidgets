package com.graphium.widgetprovider.widget.task

import android.content.Context
import android.content.SharedPreferences

enum class WidgetVisualStyle(val id: String, val label: String) {
    MATERIAL_YOU("material", "Material You"),
    CYBER_HUD("hud", "Cyber HUD"),
    FROSTED_GLASS("glass", "Frosted Glass");

    companion object {
        fun fromId(id: String?): WidgetVisualStyle =
            entries.firstOrNull { it.id == id } ?: MATERIAL_YOU
    }
}

enum class TaskWidgetKind(
    val key: String,
    val defaultTitle: String,
    val configSubtitle: String,
) {
    CONNECTIVITY("connectivity", "Connectivity", "Customize quick toggles & visual style"),
    NOTES("notes", "Quick Note", "Pin a note on your home screen & tap to open Notes"),
    CALL("call", "Quick Call", "Set speed-dial contacts & call actions"),
    CONTACTS("contacts", "Favorite Contact", "Configure pinned contact for 1-tap call & SMS"),
    SMS("sms", "Quick SMS", "Set favorite recipient & quick message draft"),
    ALARM("alarm", "Next Alarm", "Configure quick-alarm preset & display"),
    TIMER("timer", "Quick Timer", "Customize 3 one-tap countdown presets"),
    STOPWATCH("stopwatch", "Stopwatch", "Configure session label & visual style"),
    MEDIA("media", "Media Deck", "Pick preferred music/media app & theme"),
    CALCULATOR("calculator", "Calculator Hub", "Choose default launch mode & tip shortcut"),
    AUTOMATION("automation", "Automation Hub", "Pin routine info & quick rule shortcuts"),
}

data class ConnectivitySlotOption(val key: String, val label: String)

object TaskWidgetPrefs {

    private const val PREFS_NAME = "graphium_task_widget_prefs"

    val connectivityOptions: List<ConnectivitySlotOption> = listOf(
        ConnectivitySlotOption("wifi", "Wi-Fi"),
        ConnectivitySlotOption("bluetooth", "Bluetooth"),
        ConnectivitySlotOption("mobile_data", "Internet"),
        ConnectivitySlotOption("hotspot", "Hotspot"),
        ConnectivitySlotOption("airplane", "Airplane"),
        ConnectivitySlotOption("nfc", "NFC"),
        ConnectivitySlotOption("vpn", "VPN"),
        ConnectivitySlotOption("battery", "Battery"),
    )

    val mediaAppOptions: List<Pair<String, String>> = listOf(
        "com.graphium.musicplayer" to "Graphium Music",
        "com.graphium.mediaplayer" to "Graphium Media",
        "com.google.android.youtube" to "YouTube",
        "" to "System Default",
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun k(widgetId: Int, field: String): String = "w_${widgetId}_$field"

    fun getStyle(context: Context, widgetId: Int): WidgetVisualStyle =
        WidgetVisualStyle.fromId(prefs(context).getString(k(widgetId, "style"), null))

    fun setStyle(context: Context, widgetId: Int, style: WidgetVisualStyle) {
        prefs(context).edit().putString(k(widgetId, "style"), style.id).apply()
    }

    fun getString(context: Context, widgetId: Int, field: String, default: String): String =
        prefs(context).getString(k(widgetId, field), null)?.takeIf { it.isNotBlank() } ?: default

    fun getRawString(context: Context, widgetId: Int, field: String, default: String = ""): String =
        prefs(context).getString(k(widgetId, field), default) ?: default

    fun getInt(context: Context, widgetId: Int, field: String, default: Int): Int =
        prefs(context).getInt(k(widgetId, field), default)

    fun getLong(context: Context, widgetId: Int, field: String, default: Long): Long =
        prefs(context).getLong(k(widgetId, field), default)

    fun getBoolean(context: Context, widgetId: Int, field: String, default: Boolean): Boolean =
        prefs(context).getBoolean(k(widgetId, field), default)

    fun edit(context: Context, widgetId: Int, block: WidgetPrefsEditor.() -> Unit) {
        val editor = prefs(context).edit()
        WidgetPrefsEditor(widgetId, editor).apply(block)
        editor.apply()
    }

    fun clearWidget(context: Context, widgetId: Int) {
        val sp = prefs(context)
        val prefix = "w_${widgetId}_"
        val editor = sp.edit()
        sp.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        editor.apply()
    }

    class WidgetPrefsEditor(
        private val widgetId: Int,
        private val editor: SharedPreferences.Editor,
    ) {
        fun putString(field: String, value: String) {
            editor.putString(k(widgetId, field), value)
        }

        fun putInt(field: String, value: Int) {
            editor.putInt(k(widgetId, field), value)
        }

        fun putLong(field: String, value: Long) {
            editor.putLong(k(widgetId, field), value)
        }

        fun putBoolean(field: String, value: Boolean) {
            editor.putBoolean(k(widgetId, field), value)
        }
    }
}
