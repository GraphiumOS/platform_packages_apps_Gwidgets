package com.graphium.widgetprovider.widget.clock

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.TextClock
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.DynamicColors
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.graphium.widgetprovider.R

class WorldClockConfigActivity : AppCompatActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var selectedCity1: WorldCity = WorldClockPrefs.defaultCity1
    private var selectedCity2: WorldCity = WorldClockPrefs.defaultCity2

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContentView(R.layout.activity_world_clock_config)
        val root = findViewById<android.view.View>(R.id.config_root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val (saved1, saved2) = WorldClockPrefs.loadCities(this, appWidgetId)
        selectedCity1 = saved1
        selectedCity2 = saved2

        val cities = WorldClockPrefs.supportedCities
        val cityNames = cities.map { it.displayName }

        val city1Dropdown = findViewById<MaterialAutoCompleteTextView>(R.id.city_1_dropdown)
        val city2Dropdown = findViewById<MaterialAutoCompleteTextView>(R.id.city_2_dropdown)

        city1Dropdown.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, cityNames))
        city2Dropdown.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, cityNames))

        city1Dropdown.setText(selectedCity1.displayName, false)
        city2Dropdown.setText(selectedCity2.displayName, false)

        city1Dropdown.setOnItemClickListener { _, _, position, _ ->
            selectedCity1 = cities[position]
            updateLivePreview()
        }

        city2Dropdown.setOnItemClickListener { _, _, position, _ ->
            selectedCity2 = cities[position]
            updateLivePreview()
        }

        updateLivePreview()

        findViewById<MaterialButton>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
            WorldClockPrefs.saveCities(this, appWidgetId, selectedCity1, selectedCity2)
            val appWidgetManager = AppWidgetManager.getInstance(this)
            GraphiumWorldClockWidgetProvider().updateWidget(this, appWidgetManager, appWidgetId)

            val resultIntent = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun updateLivePreview() {
        findViewById<TextView>(R.id.world_city_1_name).text = selectedCity1.displayName
        findViewById<TextClock>(R.id.world_city_1_time).timeZone = selectedCity1.timeZoneId
        findViewById<TextView>(R.id.world_city_2_name).text = selectedCity2.displayName
        findViewById<TextClock>(R.id.world_city_2_time).timeZone = selectedCity2.timeZoneId
    }
}
