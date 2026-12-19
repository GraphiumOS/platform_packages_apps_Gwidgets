package com.graphium.widgetprovider.widget.task

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.color.DynamicColors
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.graphium.widgetprovider.R

/**
 * Per-widget configuration & preferences activity opened via Launcher3 long-press
 * ("Widget settings" / reconfigurable) or the widget's settings icon.
 *
 * Automatically adapts its preference fields to the specific widget instance [appWidgetId].
 */
class TaskWidgetConfigActivity : AppCompatActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var widgetKind: TaskWidgetKind
    private var providerClassName: String = ""

    private val saveCallbacks = mutableListOf<() -> Unit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        providerClassName = info?.provider?.className.orEmpty()
        widgetKind = resolveKind(providerClassName)

        setContentView(R.layout.activity_task_widget_config)
        val root = findViewById<View>(R.id.task_config_root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<TextView>(R.id.task_config_title).text = "${widgetKind.defaultTitle} Settings"
        findViewById<TextView>(R.id.task_config_subtitle).text = widgetKind.configSubtitle

        val fieldsContainer = findViewById<LinearLayout>(R.id.task_config_fields)
        buildCommonControls(fieldsContainer)
        buildKindSpecificControls(fieldsContainer)

        findViewById<MaterialButton>(R.id.btn_task_reset).setOnClickListener {
            TaskWidgetPrefs.clearWidget(this, appWidgetId)
            refreshTargetWidget()
            recreate()
        }

        findViewById<MaterialButton>(R.id.btn_task_cancel).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btn_task_save).setOnClickListener {
            saveCallbacks.forEach { it.invoke() }
            refreshTargetWidget()
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }
    }

    private fun buildCommonControls(parent: LinearLayout) {
        // 1. Visual Style selector
        addSectionLabel(parent, "Visual Theme")
        val savedStyle = TaskWidgetPrefs.getStyle(this, appWidgetId)
        var chosenStyle = savedStyle
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            isSelectionRequired = true
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            lp.bottomMargin = dp(12)
            layoutParams = lp
        }
        WidgetVisualStyle.entries.forEach { style ->
            val chip = Chip(this, null, com.google.android.material.R.attr.chipStyle).apply {
                id = View.generateViewId()
                text = style.label
                isCheckable = true
                isChecked = style == savedStyle
                setOnClickListener { chosenStyle = style }
            }
            chipGroup.addView(chip)
        }
        parent.addView(chipGroup)
        saveCallbacks += { TaskWidgetPrefs.setStyle(this, appWidgetId, chosenStyle) }

        // 2. Custom Header Title
        addSectionLabel(parent, "Widget Preferences")
        val titleField = addTextField(
            parent = parent,
            hint = "Widget Title",
            initial = TaskWidgetPrefs.getString(this, appWidgetId, "title", widgetKind.defaultTitle),
        )
        saveCallbacks += {
            TaskWidgetPrefs.edit(this, appWidgetId) {
                putString("title", titleField.text?.toString()?.trim().orEmpty())
            }
        }
    }

    private fun buildKindSpecificControls(parent: LinearLayout) {
        when (widgetKind) {
            TaskWidgetKind.CONNECTIVITY -> {
                val options = TaskWidgetPrefs.connectivityOptions
                val labels = options.map { it.label }
                val defaults = listOf("wifi", "bluetooth", "mobile_data", "hotspot")
                defaults.forEachIndexed { idx, defKey ->
                    val fieldKey = "slot_${idx + 1}"
                    val currentKey = TaskWidgetPrefs.getString(this, appWidgetId, fieldKey, defKey)
                    val initialLabel = options.firstOrNull { it.key == currentKey }?.label ?: labels[idx]
                    val dropdown = addDropdownField(parent, "Quick Tile ${idx + 1}", labels, initialLabel)
                    saveCallbacks += {
                        val chosenText = dropdown.text?.toString().orEmpty()
                        val matchedKey = options.firstOrNull { it.label == chosenText }?.key ?: defKey
                        TaskWidgetPrefs.edit(this, appWidgetId) { putString(fieldKey, matchedKey) }
                    }
                }
            }

            TaskWidgetKind.NOTES -> {
                val noteBody = addTextField(
                    parent = parent,
                    hint = "Pinned Note Content",
                    initial = TaskWidgetPrefs.getRawString(
                        this,
                        appWidgetId,
                        "note_body",
                        "Tap to open Notes or long-press widget to edit your pinned note.",
                    ),
                    multiline = true,
                )
                val showStamp = addSwitchField(
                    parent = parent,
                    label = "Show quick action badge",
                    initial = TaskWidgetPrefs.getBoolean(this, appWidgetId, "show_badge", true),
                )
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("note_body", noteBody.text?.toString().orEmpty())
                        putBoolean("show_badge", showStamp.isChecked)
                    }
                }
            }

            TaskWidgetKind.CALL -> {
                val n1 = addTextField(parent, "Speed Dial 1 Name", TaskWidgetPrefs.getString(this, appWidgetId, "speed_name_1", "Home"))
                val p1 = addTextField(parent, "Speed Dial 1 Phone Number", TaskWidgetPrefs.getRawString(this, appWidgetId, "speed_num_1", ""), InputType.TYPE_CLASS_PHONE)
                val n2 = addTextField(parent, "Speed Dial 2 Name", TaskWidgetPrefs.getString(this, appWidgetId, "speed_name_2", "Work"))
                val p2 = addTextField(parent, "Speed Dial 2 Phone Number", TaskWidgetPrefs.getRawString(this, appWidgetId, "speed_num_2", ""), InputType.TYPE_CLASS_PHONE)
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("speed_name_1", n1.text?.toString()?.trim().orEmpty())
                        putString("speed_num_1", p1.text?.toString()?.trim().orEmpty())
                        putString("speed_name_2", n2.text?.toString()?.trim().orEmpty())
                        putString("speed_num_2", p2.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.CONTACTS -> {
                val name = addTextField(parent, "Contact Name", TaskWidgetPrefs.getString(this, appWidgetId, "contact_name", "Favorite Contact"))
                val phone = addTextField(parent, "Phone Number", TaskWidgetPrefs.getRawString(this, appWidgetId, "contact_phone", ""), InputType.TYPE_CLASS_PHONE)
                val note = addTextField(parent, "Relationship / Label", TaskWidgetPrefs.getString(this, appWidgetId, "contact_note", "Tap to Call or Message"))
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("contact_name", name.text?.toString()?.trim().orEmpty())
                        putString("contact_phone", phone.text?.toString()?.trim().orEmpty())
                        putString("contact_note", note.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.SMS -> {
                val name = addTextField(parent, "Quick Recipient Name", TaskWidgetPrefs.getString(this, appWidgetId, "sms_name", "Quick Text"))
                val num = addTextField(parent, "Recipient Phone Number", TaskWidgetPrefs.getRawString(this, appWidgetId, "sms_num", ""), InputType.TYPE_CLASS_PHONE)
                val draft = addTextField(parent, "Prefilled Quick Message", TaskWidgetPrefs.getString(this, appWidgetId, "sms_draft", "On my way!"))
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("sms_name", name.text?.toString()?.trim().orEmpty())
                        putString("sms_num", num.text?.toString()?.trim().orEmpty())
                        putString("sms_draft", draft.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.ALARM -> {
                val hour = addTextField(
                    parent,
                    "Quick Alarm Hour (0–23)",
                    TaskWidgetPrefs.getInt(this, appWidgetId, "alarm_hour", 7).toString(),
                    InputType.TYPE_CLASS_NUMBER,
                )
                val minute = addTextField(
                    parent,
                    "Quick Alarm Minute (0–59)",
                    TaskWidgetPrefs.getInt(this, appWidgetId, "alarm_minute", 0).toString(),
                    InputType.TYPE_CLASS_NUMBER,
                )
                val label = addTextField(
                    parent,
                    "Quick Alarm Label",
                    TaskWidgetPrefs.getString(this, appWidgetId, "alarm_label", "Morning Alarm"),
                )
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putInt("alarm_hour", (hour.text?.toString()?.toIntOrNull() ?: 7).coerceIn(0, 23))
                        putInt("alarm_minute", (minute.text?.toString()?.toIntOrNull() ?: 0).coerceIn(0, 59))
                        putString("alarm_label", label.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.TIMER -> {
                val m1 = addTextField(parent, "Preset 1 (minutes)", TaskWidgetPrefs.getInt(this, appWidgetId, "timer_m1", 5).toString(), InputType.TYPE_CLASS_NUMBER)
                val m2 = addTextField(parent, "Preset 2 (minutes)", TaskWidgetPrefs.getInt(this, appWidgetId, "timer_m2", 15).toString(), InputType.TYPE_CLASS_NUMBER)
                val m3 = addTextField(parent, "Preset 3 (minutes)", TaskWidgetPrefs.getInt(this, appWidgetId, "timer_m3", 25).toString(), InputType.TYPE_CLASS_NUMBER)
                val lbl = addTextField(parent, "Timer Label", TaskWidgetPrefs.getString(this, appWidgetId, "timer_label", "Focus Timer"))
                val skipUi = addSwitchField(parent, "Start timer immediately (skip clock UI)", TaskWidgetPrefs.getBoolean(this, appWidgetId, "timer_skip_ui", true))
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putInt("timer_m1", (m1.text?.toString()?.toIntOrNull() ?: 5).coerceIn(1, 240))
                        putInt("timer_m2", (m2.text?.toString()?.toIntOrNull() ?: 15).coerceIn(1, 240))
                        putInt("timer_m3", (m3.text?.toString()?.toIntOrNull() ?: 25).coerceIn(1, 240))
                        putString("timer_label", lbl.text?.toString()?.trim().orEmpty())
                        putBoolean("timer_skip_ui", skipUi.isChecked)
                    }
                }
            }

            TaskWidgetKind.STOPWATCH -> {
                val lbl = addTextField(parent, "Session Label", TaskWidgetPrefs.getString(this, appWidgetId, "sw_label", "Focus Sprint"))
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("sw_label", lbl.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.MEDIA -> {
                val opts = TaskWidgetPrefs.mediaAppOptions
                val labels = opts.map { it.second }
                val currentPkg = TaskWidgetPrefs.getRawString(this, appWidgetId, "media_pkg", "com.graphium.musicplayer")
                val initialLabel = opts.firstOrNull { it.first == currentPkg }?.second ?: labels.first()
                val appDropdown = addDropdownField(parent, "Preferred Media App", labels, initialLabel)
                val sub = addTextField(parent, "Subtitle / Deck Label", TaskWidgetPrefs.getString(this, appWidgetId, "media_sub", "Tap controls or open player"))
                saveCallbacks += {
                    val picked = appDropdown.text?.toString().orEmpty()
                    val pkg = opts.firstOrNull { it.second == picked }?.first ?: "com.graphium.musicplayer"
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("media_pkg", pkg)
                        putString("media_sub", sub.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.CALCULATOR -> {
                val openConv = addSwitchField(
                    parent,
                    "Open Unit Converter on primary tap",
                    TaskWidgetPrefs.getBoolean(this, appWidgetId, "calc_open_converter", false),
                )
                val tip = addTextField(
                    parent,
                    "Quick Reference Formula / Note",
                    TaskWidgetPrefs.getString(this, appWidgetId, "calc_note", "Scientific • Unit Converter"),
                )
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putBoolean("calc_open_converter", openConv.isChecked)
                        putString("calc_note", tip.text?.toString()?.trim().orEmpty())
                    }
                }
            }

            TaskWidgetKind.AUTOMATION -> {
                val routine = addTextField(parent, "Pinned Routine Label", TaskWidgetPrefs.getString(this, appWidgetId, "auto_routine", "Smart Automations"))
                val trigger = addTextField(parent, "Trigger / Status Note", TaskWidgetPrefs.getString(this, appWidgetId, "auto_trigger", "Manage triggers & create rules"))
                saveCallbacks += {
                    TaskWidgetPrefs.edit(this, appWidgetId) {
                        putString("auto_routine", routine.text?.toString()?.trim().orEmpty())
                        putString("auto_trigger", trigger.text?.toString()?.trim().orEmpty())
                    }
                }
            }
        }
    }

    private fun addSectionLabel(parent: LinearLayout, text: String) {
        val tv = TextView(this).apply {
            this.text = text
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            lp.topMargin = dp(8)
            lp.bottomMargin = dp(6)
            layoutParams = lp
        }
        parent.addView(tv)
    }

    private fun addTextField(
        parent: LinearLayout,
        hint: String,
        initial: String,
        inputType: Int = InputType.TYPE_CLASS_TEXT,
        multiline: Boolean = false,
    ): TextInputEditText {
        val til = TextInputLayout(
            this,
            null,
            com.google.android.material.R.attr.textInputOutlinedStyle,
        ).apply {
            this.hint = hint
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            lp.bottomMargin = dp(10)
            layoutParams = lp
        }
        val edit = TextInputEditText(til.context).apply {
            setText(initial)
            if (multiline) {
                this.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                minLines = 3
                maxLines = 6
            } else {
                this.inputType = inputType
                isSingleLine = true
            }
        }
        til.addView(edit)
        parent.addView(til)
        return edit
    }

    private fun addDropdownField(
        parent: LinearLayout,
        hint: String,
        items: List<String>,
        initial: String,
    ): MaterialAutoCompleteTextView {
        val til = TextInputLayout(
            this,
            null,
            com.google.android.material.R.attr.textInputOutlinedExposedDropdownMenuStyle,
        ).apply {
            this.hint = hint
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            lp.bottomMargin = dp(10)
            layoutParams = lp
        }
        val auto = MaterialAutoCompleteTextView(til.context).apply {
            inputType = InputType.TYPE_NULL
            setAdapter(ArrayAdapter(this@TaskWidgetConfigActivity, android.R.layout.simple_list_item_1, items))
            setText(initial, false)
        }
        til.addView(auto)
        parent.addView(til)
        return auto
    }

    private fun addSwitchField(
        parent: LinearLayout,
        label: String,
        initial: Boolean,
    ): MaterialSwitch {
        val sw = MaterialSwitch(this).apply {
            text = label
            isChecked = initial
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            lp.topMargin = dp(4)
            lp.bottomMargin = dp(10)
            layoutParams = lp
        }
        parent.addView(sw)
        return sw
    }

    private fun refreshTargetWidget() {
        val mgr = AppWidgetManager.getInstance(this)
        val provider: BaseTaskWidgetProvider = when (widgetKind) {
            TaskWidgetKind.CONNECTIVITY -> ConnectivityWidgetProvider()
            TaskWidgetKind.NOTES -> NotesWidgetProvider()
            TaskWidgetKind.CALL -> CallWidgetProvider()
            TaskWidgetKind.CONTACTS -> ContactsWidgetProvider()
            TaskWidgetKind.SMS -> SmsWidgetProvider()
            TaskWidgetKind.ALARM -> AlarmWidgetProvider()
            TaskWidgetKind.TIMER -> TimerWidgetProvider()
            TaskWidgetKind.STOPWATCH -> StopwatchWidgetProvider()
            TaskWidgetKind.MEDIA -> MediaWidgetProvider()
            TaskWidgetKind.CALCULATOR -> CalculatorWidgetProvider()
            TaskWidgetKind.AUTOMATION -> AutomationWidgetProvider()
        }
        provider.updateWidget(this, mgr, appWidgetId)
    }

    private fun resolveKind(className: String): TaskWidgetKind = when {
        className.contains("Connectivity") -> TaskWidgetKind.CONNECTIVITY
        className.contains("Notes") -> TaskWidgetKind.NOTES
        className.contains("Call") -> TaskWidgetKind.CALL
        className.contains("Contacts") -> TaskWidgetKind.CONTACTS
        className.contains("Sms") -> TaskWidgetKind.SMS
        className.contains("Alarm") -> TaskWidgetKind.ALARM
        className.contains("Timer") -> TaskWidgetKind.TIMER
        className.contains("Stopwatch") -> TaskWidgetKind.STOPWATCH
        className.contains("Media") -> TaskWidgetKind.MEDIA
        className.contains("Calculator") -> TaskWidgetKind.CALCULATOR
        className.contains("Automation") -> TaskWidgetKind.AUTOMATION
        else -> TaskWidgetKind.CONNECTIVITY
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
