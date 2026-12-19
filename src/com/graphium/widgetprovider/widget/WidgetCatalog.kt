package com.graphium.widgetprovider.widget

import android.appwidget.AppWidgetProvider
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import com.graphium.widgetprovider.R
import com.graphium.widgetprovider.widget.clock.GraphiumCapsuleDigitalWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumCloverAnalogWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumCyberHudWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumGlassHorizonWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumKineticDualWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumMinimalAnalogWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumOrbitalAnalogWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumPillDigitalWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumScallopedAnalogWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumSplitFlapWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumSquircleAnalogWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumStackedDigitalWidgetProvider
import com.graphium.widgetprovider.widget.clock.GraphiumWorldClockWidgetProvider
import com.graphium.widgetprovider.widget.task.AlarmWidgetProvider
import com.graphium.widgetprovider.widget.task.AutomationWidgetProvider
import com.graphium.widgetprovider.widget.task.CalculatorWidgetProvider
import com.graphium.widgetprovider.widget.task.CallWidgetProvider
import com.graphium.widgetprovider.widget.task.ConnectivityWidgetProvider
import com.graphium.widgetprovider.widget.task.ContactsWidgetProvider
import com.graphium.widgetprovider.widget.task.MediaWidgetProvider
import com.graphium.widgetprovider.widget.task.NotesWidgetProvider
import com.graphium.widgetprovider.widget.task.SmsWidgetProvider
import com.graphium.widgetprovider.widget.task.StopwatchWidgetProvider
import com.graphium.widgetprovider.widget.task.TimerWidgetProvider

enum class WidgetCategory {
    TASKS,
    COMMUNICATION,
    TIME_MEDIA,
    CLOCKS,
}

enum class WidgetCollectionFilter {
    ALL,
    TASKS,
    COMMUNICATION,
    TIME_MEDIA,
    CLOCKS,
    FUTURE_LAB,
}

enum class PreviewAspect {
    SQUARE,
    CAPSULE,
    WIDE_COMPACT,
    WIDE_TALL,
}

data class WidgetSpec(
    val id: String,
    val category: WidgetCategory,
    val isFutureLab: Boolean,
    val useGlassBackdrop: Boolean = false,
    @param:StringRes val nameRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:StringRes val sizeBadgeRes: Int,
    @param:LayoutRes val previewLayoutRes: Int,
    val previewAspect: PreviewAspect,
    val providerClass: Class<out AppWidgetProvider>,
)

/**
 * Central registry of all widgets provided by Graphium Widgets:
 * Task Hubs (Connectivity, Notes, Calculator, Automation),
 * Communication (Call, Contacts, SMS),
 * Time & Media (Alarm, Timer, Stopwatch, Media Deck),
 * and Clocks (Future Lab + Classic).
 */
object WidgetCatalog {

    val allWidgets: List<WidgetSpec> = listOf(
        // Tasks & Utilities
        WidgetSpec(
            id = "graphium_connectivity",
            category = WidgetCategory.TASKS,
            isFutureLab = false,
            nameRes = R.string.widget_connectivity_name,
            descriptionRes = R.string.widget_connectivity_desc,
            sizeBadgeRes = R.string.widget_connectivity_size,
            previewLayoutRes = R.layout.widget_graphium_connectivity,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = ConnectivityWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_notes",
            category = WidgetCategory.TASKS,
            isFutureLab = false,
            nameRes = R.string.widget_notes_name,
            descriptionRes = R.string.widget_notes_desc,
            sizeBadgeRes = R.string.widget_notes_size,
            previewLayoutRes = R.layout.widget_graphium_notes,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = NotesWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_calculator",
            category = WidgetCategory.TASKS,
            isFutureLab = false,
            nameRes = R.string.widget_calculator_name,
            descriptionRes = R.string.widget_calculator_desc,
            sizeBadgeRes = R.string.widget_calculator_size,
            previewLayoutRes = R.layout.widget_graphium_calculator,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = CalculatorWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_automation",
            category = WidgetCategory.TASKS,
            isFutureLab = true,
            nameRes = R.string.widget_automation_name,
            descriptionRes = R.string.widget_automation_desc,
            sizeBadgeRes = R.string.widget_automation_size,
            previewLayoutRes = R.layout.widget_graphium_automation,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = AutomationWidgetProvider::class.java,
        ),

        // Communication (Call, Contacts, SMS)
        WidgetSpec(
            id = "graphium_call",
            category = WidgetCategory.COMMUNICATION,
            isFutureLab = false,
            nameRes = R.string.widget_call_name,
            descriptionRes = R.string.widget_call_desc,
            sizeBadgeRes = R.string.widget_call_size,
            previewLayoutRes = R.layout.widget_graphium_call,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = CallWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_contacts",
            category = WidgetCategory.COMMUNICATION,
            isFutureLab = false,
            nameRes = R.string.widget_contacts_name,
            descriptionRes = R.string.widget_contacts_desc,
            sizeBadgeRes = R.string.widget_contacts_size,
            previewLayoutRes = R.layout.widget_graphium_contacts,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = ContactsWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_sms",
            category = WidgetCategory.COMMUNICATION,
            isFutureLab = false,
            nameRes = R.string.widget_sms_name,
            descriptionRes = R.string.widget_sms_desc,
            sizeBadgeRes = R.string.widget_sms_size,
            previewLayoutRes = R.layout.widget_graphium_sms,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = SmsWidgetProvider::class.java,
        ),

        // Time & Media (Alarm, Timer, Stopwatch, Media)
        WidgetSpec(
            id = "graphium_alarm",
            category = WidgetCategory.TIME_MEDIA,
            isFutureLab = false,
            nameRes = R.string.widget_alarm_name,
            descriptionRes = R.string.widget_alarm_desc,
            sizeBadgeRes = R.string.widget_alarm_size,
            previewLayoutRes = R.layout.widget_graphium_alarm,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = AlarmWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_timer",
            category = WidgetCategory.TIME_MEDIA,
            isFutureLab = false,
            nameRes = R.string.widget_timer_name,
            descriptionRes = R.string.widget_timer_desc,
            sizeBadgeRes = R.string.widget_timer_size,
            previewLayoutRes = R.layout.widget_graphium_timer,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = TimerWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_stopwatch",
            category = WidgetCategory.TIME_MEDIA,
            isFutureLab = false,
            nameRes = R.string.widget_stopwatch_name,
            descriptionRes = R.string.widget_stopwatch_desc,
            sizeBadgeRes = R.string.widget_stopwatch_size,
            previewLayoutRes = R.layout.widget_graphium_stopwatch,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = StopwatchWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_media",
            category = WidgetCategory.TIME_MEDIA,
            isFutureLab = false,
            nameRes = R.string.widget_media_name,
            descriptionRes = R.string.widget_media_desc,
            sizeBadgeRes = R.string.widget_media_size,
            previewLayoutRes = R.layout.widget_graphium_media,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = MediaWidgetProvider::class.java,
        ),

        // Future Lab clock collection
        WidgetSpec(
            id = "graphium_orbital_analog",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            nameRes = R.string.widget_orbital_analog_name,
            descriptionRes = R.string.widget_orbital_analog_desc,
            sizeBadgeRes = R.string.widget_orbital_analog_size,
            previewLayoutRes = R.layout.widget_graphium_orbital_analog,
            previewAspect = PreviewAspect.SQUARE,
            providerClass = GraphiumOrbitalAnalogWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_cyber_hud",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            nameRes = R.string.widget_cyber_hud_name,
            descriptionRes = R.string.widget_cyber_hud_desc,
            sizeBadgeRes = R.string.widget_cyber_hud_size,
            previewLayoutRes = R.layout.widget_graphium_cyber_hud,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = GraphiumCyberHudWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_clover_analog",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            nameRes = R.string.widget_clover_analog_name,
            descriptionRes = R.string.widget_clover_analog_desc,
            sizeBadgeRes = R.string.widget_clover_analog_size,
            previewLayoutRes = R.layout.widget_graphium_clover_analog,
            previewAspect = PreviewAspect.SQUARE,
            providerClass = GraphiumCloverAnalogWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_split_flap",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            nameRes = R.string.widget_split_flap_name,
            descriptionRes = R.string.widget_split_flap_desc,
            sizeBadgeRes = R.string.widget_split_flap_size,
            previewLayoutRes = R.layout.widget_graphium_split_flap,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = GraphiumSplitFlapWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_glass_horizon",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            useGlassBackdrop = true,
            nameRes = R.string.widget_glass_horizon_name,
            descriptionRes = R.string.widget_glass_horizon_desc,
            sizeBadgeRes = R.string.widget_glass_horizon_size,
            previewLayoutRes = R.layout.widget_graphium_glass_horizon,
            previewAspect = PreviewAspect.WIDE_COMPACT,
            providerClass = GraphiumGlassHorizonWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_kinetic_dual",
            category = WidgetCategory.CLOCKS,
            isFutureLab = true,
            nameRes = R.string.widget_kinetic_dual_name,
            descriptionRes = R.string.widget_kinetic_dual_desc,
            sizeBadgeRes = R.string.widget_kinetic_dual_size,
            previewLayoutRes = R.layout.widget_graphium_kinetic_dual,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = GraphiumKineticDualWidgetProvider::class.java,
        ),

        // Classic clock collection
        WidgetSpec(
            id = "graphium_scalloped_analog",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_scalloped_analog_name,
            descriptionRes = R.string.widget_scalloped_analog_desc,
            sizeBadgeRes = R.string.widget_scalloped_analog_size,
            previewLayoutRes = R.layout.widget_graphium_scalloped_analog,
            previewAspect = PreviewAspect.SQUARE,
            providerClass = GraphiumScallopedAnalogWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_stacked_digital",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_stacked_digital_name,
            descriptionRes = R.string.widget_stacked_digital_desc,
            sizeBadgeRes = R.string.widget_stacked_digital_size,
            previewLayoutRes = R.layout.widget_graphium_stacked_digital,
            previewAspect = PreviewAspect.CAPSULE,
            providerClass = GraphiumStackedDigitalWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_capsule_digital",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_capsule_digital_name,
            descriptionRes = R.string.widget_capsule_digital_desc,
            sizeBadgeRes = R.string.widget_capsule_digital_size,
            previewLayoutRes = R.layout.widget_graphium_capsule_digital,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = GraphiumCapsuleDigitalWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_pill_digital",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_pill_digital_name,
            descriptionRes = R.string.widget_pill_digital_desc,
            sizeBadgeRes = R.string.widget_pill_digital_size,
            previewLayoutRes = R.layout.widget_graphium_pill_digital,
            previewAspect = PreviewAspect.WIDE_COMPACT,
            providerClass = GraphiumPillDigitalWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_minimal_analog",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_minimal_analog_name,
            descriptionRes = R.string.widget_minimal_analog_desc,
            sizeBadgeRes = R.string.widget_minimal_analog_size,
            previewLayoutRes = R.layout.widget_graphium_minimal_analog,
            previewAspect = PreviewAspect.SQUARE,
            providerClass = GraphiumMinimalAnalogWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_squircle_analog",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_squircle_analog_name,
            descriptionRes = R.string.widget_squircle_analog_desc,
            sizeBadgeRes = R.string.widget_squircle_analog_size,
            previewLayoutRes = R.layout.widget_graphium_squircle_analog,
            previewAspect = PreviewAspect.SQUARE,
            providerClass = GraphiumSquircleAnalogWidgetProvider::class.java,
        ),
        WidgetSpec(
            id = "graphium_world_clock",
            category = WidgetCategory.CLOCKS,
            isFutureLab = false,
            nameRes = R.string.widget_world_clock_name,
            descriptionRes = R.string.widget_world_clock_desc,
            sizeBadgeRes = R.string.widget_world_clock_size,
            previewLayoutRes = R.layout.widget_graphium_world_clock,
            previewAspect = PreviewAspect.WIDE_TALL,
            providerClass = GraphiumWorldClockWidgetProvider::class.java,
        ),
    )

    fun widgets(filter: WidgetCollectionFilter): List<WidgetSpec> =
        when (filter) {
            WidgetCollectionFilter.ALL -> allWidgets
            WidgetCollectionFilter.TASKS -> allWidgets.filter { it.category == WidgetCategory.TASKS }
            WidgetCollectionFilter.COMMUNICATION -> allWidgets.filter { it.category == WidgetCategory.COMMUNICATION }
            WidgetCollectionFilter.TIME_MEDIA -> allWidgets.filter { it.category == WidgetCategory.TIME_MEDIA }
            WidgetCollectionFilter.CLOCKS -> allWidgets.filter { it.category == WidgetCategory.CLOCKS }
            WidgetCollectionFilter.FUTURE_LAB -> allWidgets.filter { it.isFutureLab }
        }
}
