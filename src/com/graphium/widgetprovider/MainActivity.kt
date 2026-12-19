package com.graphium.widgetprovider

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.color.DynamicColors
import com.google.android.material.snackbar.Snackbar
import com.graphium.widgetprovider.widget.WidgetCatalog
import com.graphium.widgetprovider.widget.WidgetCollectionFilter
import com.graphium.widgetprovider.widget.WidgetSpec
import com.graphium.widgetprovider.widget.clock.ClockAlarmHelper

class MainActivity : AppCompatActivity() {

    private lateinit var rootView: View
    private lateinit var showcaseAdapter: WidgetShowcaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        rootView = findViewById(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Chip>(R.id.chip_coming_soon).setOnClickListener {
            Snackbar.make(rootView, R.string.coming_soon_hint, Snackbar.LENGTH_SHORT).show()
        }

        showcaseAdapter = WidgetShowcaseAdapter(
            initialWidgets = WidgetCatalog.widgets(WidgetCollectionFilter.ALL),
            onAddClicked = ::requestPinWidget,
        )

        val recyclerView = findViewById<RecyclerView>(R.id.widget_list)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = showcaseAdapter

        val chipGroup = findViewById<ChipGroup>(R.id.category_chip_group)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            showcaseAdapter.submitWidgets(WidgetCatalog.widgets(filterForChip(checkedIds.firstOrNull())))
        }
    }

    override fun onResume() {
        super.onResume()
        ClockAlarmHelper.refreshAllAlarmWidgets(this)
        val chipGroup = findViewById<ChipGroup>(R.id.category_chip_group)
        showcaseAdapter.submitWidgets(WidgetCatalog.widgets(filterForChip(chipGroup.checkedChipId)))
    }

    private fun filterForChip(chipId: Int?): WidgetCollectionFilter = when (chipId) {
        R.id.chip_tasks -> WidgetCollectionFilter.TASKS
        R.id.chip_communication -> WidgetCollectionFilter.COMMUNICATION
        R.id.chip_time_media -> WidgetCollectionFilter.TIME_MEDIA
        R.id.chip_clocks -> WidgetCollectionFilter.CLOCKS
        R.id.chip_future_lab -> WidgetCollectionFilter.FUTURE_LAB
        else -> WidgetCollectionFilter.ALL
    }

    private fun requestPinWidget(spec: WidgetSpec) {
        val widgetName = getString(spec.nameRes)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val appWidgetManager = AppWidgetManager.getInstance(this)
            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                val provider = ComponentName(this, spec.providerClass)
                val requested = appWidgetManager.requestPinAppWidget(provider, null, null)
                if (requested) {
                    Snackbar.make(
                        rootView,
                        getString(R.string.pin_request_sent, widgetName),
                        Snackbar.LENGTH_SHORT,
                    ).show()
                    return
                }
            }
        }

        Snackbar.make(
            rootView,
            getString(R.string.pin_not_supported, widgetName),
            Snackbar.LENGTH_LONG,
        ).show()
    }
}
