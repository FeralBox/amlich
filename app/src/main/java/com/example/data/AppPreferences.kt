package com.example.data

import android.content.Context
import com.example.lunar.CustomEvent
import com.example.weather.WeatherCity
import com.example.weather.WeatherData
import java.io.File

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

/**
 * Dual-persisted storage using synchronous SharedPreferences (.commit()) AND
 * internal filesDir JSON backups so critical user-authored data (FamilyProfile
 * and CustomEvents) is never lost across process restarts or background kills.
 */
class AppPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val familyBackupFile = File(appContext.filesDir, "family_profile_backup.json")
    private val eventsBackupFile = File(appContext.filesDir, "custom_events_backup.json")

    fun getThemeMode(): ThemeMode =
        ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.key))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).commit()
    }

    fun isWeekStartMonday(): Boolean = prefs.getBoolean(KEY_WEEK_START_MONDAY, true)

    fun setWeekStartMonday(monday: Boolean) {
        prefs.edit().putBoolean(KEY_WEEK_START_MONDAY, monday).commit()
    }

    fun getFamilyProfile(): FamilyProfile {
        val fromFile = readTextSafely(familyBackupFile)
        if (!fromFile.isNullOrBlank()) {
            val parsed = FamilyProfile.fromJsonString(fromFile)
            // Keep SharedPreferences mirrored if out of sync
            if (prefs.getString(KEY_FAMILY_PROFILE, null) != fromFile) {
                prefs.edit().putString(KEY_FAMILY_PROFILE, fromFile).commit()
            }
            return parsed
        }
        val fromPrefs = prefs.getString(KEY_FAMILY_PROFILE, null)
        if (!fromPrefs.isNullOrBlank()) {
            writeTextSafely(familyBackupFile, fromPrefs)
            return FamilyProfile.fromJsonString(fromPrefs)
        }
        return FamilyProfile()
    }

    fun setFamilyProfile(profile: FamilyProfile) {
        val json = profile.toJsonString()
        prefs.edit().putString(KEY_FAMILY_PROFILE, json).commit()
        writeTextSafely(familyBackupFile, json)
    }

    fun clearFamilyProfile() {
        prefs.edit().remove(KEY_FAMILY_PROFILE).commit()
        runCatching { if (familyBackupFile.exists()) familyBackupFile.delete() }
    }

    fun getCustomEvents(): List<CustomEvent> {
        val fromFile = readTextSafely(eventsBackupFile)
        if (!fromFile.isNullOrBlank()) {
            if (prefs.getString(KEY_CUSTOM_EVENTS, null) != fromFile) {
                prefs.edit().putString(KEY_CUSTOM_EVENTS, fromFile).commit()
            }
            return CustomEvent.listFromJsonString(fromFile)
        }
        val fromPrefs = prefs.getString(KEY_CUSTOM_EVENTS, null)
        if (!fromPrefs.isNullOrBlank()) {
            writeTextSafely(eventsBackupFile, fromPrefs)
            return CustomEvent.listFromJsonString(fromPrefs)
        }
        return emptyList()
    }

    fun setCustomEvents(events: List<CustomEvent>) {
        val json = CustomEvent.listToJsonString(events)
        prefs.edit().putString(KEY_CUSTOM_EVENTS, json).commit()
        writeTextSafely(eventsBackupFile, json)
    }

    /** Widget background opacity percentage: 0 = completely transparent, 100 = solid. */
    fun getWidgetOpacity(): Int = prefs.getInt(KEY_WIDGET_OPACITY, 75).coerceIn(0, 100)

    fun setWidgetOpacity(percent: Int) {
        prefs.edit().putInt(KEY_WIDGET_OPACITY, percent.coerceIn(0, 100)).commit()
    }

    fun getWeatherCity(): WeatherCity =
        WeatherCity.fromJson(prefs.getString(KEY_WEATHER_CITY, null)) ?: WeatherCity.DEFAULT

    fun setWeatherCity(city: WeatherCity) {
        prefs.edit().putString(KEY_WEATHER_CITY, city.toJson().toString()).commit()
    }

    fun getCachedWeather(): WeatherData? =
        WeatherData.fromJsonString(prefs.getString(KEY_CACHED_WEATHER, null))

    fun setCachedWeather(data: WeatherData) {
        prefs.edit().putString(KEY_CACHED_WEATHER, data.toJsonString()).commit()
    }

    private fun readTextSafely(file: File): String? = runCatching {
        if (file.exists() && file.canRead()) file.readText(Charsets.UTF_8) else null
    }.getOrNull()

    private fun writeTextSafely(file: File, content: String) {
        runCatching {
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(content, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "am_lich_preferences"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_WEEK_START_MONDAY = "week_start_monday"
        private const val KEY_FAMILY_PROFILE = "family_profile_json"
        private const val KEY_CUSTOM_EVENTS = "custom_events_json"
        private const val KEY_WIDGET_OPACITY = "widget_opacity_percent"
        private const val KEY_WEATHER_CITY = "weather_city_json"
        private const val KEY_CACHED_WEATHER = "cached_weather_json"
    }
}
