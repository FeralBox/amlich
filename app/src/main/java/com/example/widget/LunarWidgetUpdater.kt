package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppPreferences
import com.example.lunar.HolidayRepository
import com.example.lunar.VietnameseLunarCalendar

object LunarWidgetUpdater {

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val ids5x2 = manager.getAppWidgetIds(
            ComponentName(context, LunarWidget5x2Provider::class.java)
        )
        ids5x2.forEach { id -> update5x2Widget(context, manager, id) }

        val idsHoliday = manager.getAppWidgetIds(
            ComponentName(context, LunarWidgetHolidayProvider::class.java)
        )
        idsHoliday.forEach { id -> updateHolidayWidget(context, manager, id) }
    }

    private fun applyBackgroundOpacity(context: Context, views: RemoteViews) {
        val opacityPercent = AppPreferences(context).getWidgetOpacity()
        val alpha = ((opacityPercent / 100f) * 255f).toInt().coerceIn(0, 255)
        views.setInt(R.id.widget_bg_image, "setImageAlpha", alpha)
    }

    fun update5x2Widget(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
    ) {
        val prefs = AppPreferences(context)
        val info = VietnameseLunarCalendar.getDayInfo(VietnameseLunarCalendar.today())
        val weather = prefs.getCachedWeather()
        val city = weather?.city ?: prefs.getWeatherCity()
        val views = RemoteViews(context.packageName, R.layout.widget_lunar_5x2)
        applyBackgroundOpacity(context, views)

        views.setTextViewText(R.id.widget_5x2_solar_day, info.solar.day.toString())
        views.setTextViewText(R.id.widget_5x2_weekday, info.weekdayName)
        views.setTextViewText(
            R.id.widget_5x2_solar_full,
            "Tháng ${info.solar.month}, ${info.solar.year}",
        )
        views.setTextViewText(
            R.id.widget_5x2_lunar_full,
            "Âm ${info.lunar.day} ${info.lunar.monthName(false)}",
        )
        views.setTextViewText(
            R.id.widget_5x2_can_chi,
            "Năm ${info.canChiYear} • Ngày ${info.canChiDay}",
        )

        if (weather != null) {
            views.setTextViewText(R.id.widget_5x2_weather_city, weather.city.name)
            views.setTextViewText(R.id.widget_5x2_weather_icon, weather.shortSymbol)
            views.setTextViewText(R.id.widget_5x2_weather_desc, weather.conditionText)
            views.setTextViewText(
                R.id.widget_5x2_weather_range,
                "${weather.lowC}°–${weather.highC}°",
            )
            views.setTextViewText(R.id.widget_5x2_weather_temp, "${weather.tempC}°")
            views.setTextViewText(R.id.widget_5x2_weather_humidity, "${weather.humidity}%")
            views.setTextViewText(R.id.widget_5x2_weather_wind, "${weather.windKmh} km/h")
            val dustText = buildString {
                if (weather.pm25 != null) {
                    append("PM2.5 ${weather.pm25Label()}")
                    if (weather.aqi != null) append(" • AQI ${weather.aqi}")
                } else if (weather.aqi != null) {
                    append("AQI ${weather.aqi}")
                } else {
                    append("PM2.5 —")
                }
            }
            views.setTextViewText(R.id.widget_5x2_weather_dust, dustText)
        } else {
            views.setTextViewText(R.id.widget_5x2_weather_city, city.name)
            views.setTextViewText(R.id.widget_5x2_weather_icon, "⛅")
            views.setTextViewText(R.id.widget_5x2_weather_desc, "Mở ứng dụng cập nhật")
            views.setTextViewText(R.id.widget_5x2_weather_range, "")
            views.setTextViewText(R.id.widget_5x2_weather_temp, "--°")
            views.setTextViewText(R.id.widget_5x2_weather_humidity, "--%")
            views.setTextViewText(R.id.widget_5x2_weather_wind, "-- km/h")
            views.setTextViewText(R.id.widget_5x2_weather_dust, "PM2.5 —")
        }

        views.setOnClickPendingIntent(R.id.widget_5x2_root, createOpenAppIntent(context))
        manager.updateAppWidget(widgetId, views)
    }

    fun updateHolidayWidget(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
    ) {
        val prefs = AppPreferences(context)
        val customEvents = prefs.getCustomEvents()
        val today = VietnameseLunarCalendar.today()
        val upcoming = HolidayRepository.getUpcomingHolidays(
            from = today,
            limit = 1,
            customEvents = customEvents,
        ).firstOrNull()
        val views = RemoteViews(context.packageName, R.layout.widget_lunar_holiday)
        applyBackgroundOpacity(context, views)

        if (upcoming != null) {
            if (upcoming.daysRemaining == 0) {
                views.setTextViewText(R.id.widget_holiday_days, "0")
                views.setTextViewText(R.id.widget_holiday_days_label, "HÔM NAY")
                views.setTextViewText(R.id.widget_holiday_eyebrow, "ĐANG DIỄN RA")
            } else {
                views.setTextViewText(R.id.widget_holiday_days, upcoming.daysRemaining.toString())
                views.setTextViewText(R.id.widget_holiday_days_label, "NGÀY")
                views.setTextViewText(R.id.widget_holiday_eyebrow, "SẮP TỚI")
            }
            views.setTextViewText(R.id.widget_holiday_name, upcoming.holiday.name)
            views.setTextViewText(
                R.id.widget_holiday_dates,
                "Dương ${upcoming.solarDate.formatShort()} • Âm ${upcoming.lunarDate.formatShort()}",
            )
        } else {
            views.setTextViewText(R.id.widget_holiday_days, "—")
            views.setTextViewText(R.id.widget_holiday_days_label, "NGÀY")
            views.setTextViewText(R.id.widget_holiday_name, "Chưa có sự kiện")
            views.setTextViewText(R.id.widget_holiday_dates, "")
        }

        views.setOnClickPendingIntent(R.id.widget_holiday_root, createOpenAppIntent(context))
        manager.updateAppWidget(widgetId, views)
    }

    private fun createOpenAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
