package com.graphium.widgetprovider.widget.clock

import android.content.Context
import androidx.core.content.edit

data class WorldCity(
    val displayName: String,
    val timeZoneId: String
)

object WorldClockPrefs {
    private const val PREFS_NAME = "graphium_world_clock_prefs"
    private const val KEY_CITY_1_PREFIX = "city1_"
    private const val KEY_CITY_2_PREFIX = "city2_"

    val supportedCities: List<WorldCity> = listOf(
        WorldCity("New York", "America/New_York"),
        WorldCity("San Francisco", "America/Los_Angeles"),
        WorldCity("Chicago", "America/Chicago"),
        WorldCity("London", "Europe/London"),
        WorldCity("Paris", "Europe/Paris"),
        WorldCity("Berlin", "Europe/Berlin"),
        WorldCity("Dubai", "Asia/Dubai"),
        WorldCity("Bengaluru", "Asia/Kolkata"),
        WorldCity("Singapore", "Asia/Singapore"),
        WorldCity("Tokyo", "Asia/Tokyo"),
        WorldCity("Seoul", "Asia/Seoul"),
        WorldCity("Sydney", "Australia/Sydney")
    )

    val defaultCity1: WorldCity = supportedCities[0] // New York
    val defaultCity2: WorldCity = supportedCities[9] // Tokyo

    fun saveCities(context: Context, appWidgetId: Int, city1: WorldCity, city2: WorldCity) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_CITY_1_PREFIX + appWidgetId, city1.timeZoneId)
            putString(KEY_CITY_2_PREFIX + appWidgetId, city2.timeZoneId)
        }
    }

    fun loadCities(context: Context, appWidgetId: Int): Pair<WorldCity, WorldCity> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val zone1 = prefs.getString(KEY_CITY_1_PREFIX + appWidgetId, defaultCity1.timeZoneId)
        val zone2 = prefs.getString(KEY_CITY_2_PREFIX + appWidgetId, defaultCity2.timeZoneId)
        val city1 = supportedCities.find { it.timeZoneId == zone1 } ?: defaultCity1
        val city2 = supportedCities.find { it.timeZoneId == zone2 } ?: defaultCity2
        return city1 to city2
    }

    fun deleteCities(context: Context, appWidgetId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            remove(KEY_CITY_1_PREFIX + appWidgetId)
            remove(KEY_CITY_2_PREFIX + appWidgetId)
        }
    }
}
