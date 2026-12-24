package com.example.weather

import org.json.JSONArray
import org.json.JSONObject

data class WeatherCity(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name)
        put("region", region)
        put("lat", latitude)
        put("lon", longitude)
    }

    companion object {
        val DEFAULT = WeatherCity("Hà Nội", "Việt Nam", 21.0285, 105.8542)

        val VIETNAM_PRESETS = listOf(
            WeatherCity("Hà Nội", "Miền Bắc", 21.0285, 105.8542),
            WeatherCity("TP. Hồ Chí Minh", "Miền Nam", 10.8231, 106.6297),
            WeatherCity("Đà Nẵng", "Miền Trung", 16.0544, 108.2022),
            WeatherCity("Hải Phòng", "Miền Bắc", 20.8449, 106.6881),
            WeatherCity("Cần Thơ", "Miền Nam", 10.0452, 105.7469),
            WeatherCity("Huế", "Miền Trung", 16.4637, 107.5909),
            WeatherCity("Nha Trang", "Khánh Hòa", 12.2388, 109.1967),
            WeatherCity("Đà Lạt", "Lâm Đồng", 11.9404, 108.4583),
            WeatherCity("Vũng Tàu", "Bà Rịa - VT", 10.3460, 107.0843),
            WeatherCity("Quy Nhơn", "Bình Định", 13.7830, 109.2197),
            WeatherCity("Buôn Ma Thuột", "Đắk Lắk", 12.6667, 108.0500),
            WeatherCity("Sa Pa", "Lào Cai", 22.3364, 103.8438),
        )

        fun fromJson(raw: String?): WeatherCity? {
            if (raw.isNullOrBlank()) return null
            return try {
                val obj = JSONObject(raw)
                WeatherCity(
                    name = obj.optString("name", DEFAULT.name),
                    region = obj.optString("region", DEFAULT.region),
                    latitude = obj.getDouble("lat"),
                    longitude = obj.getDouble("lon"),
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

data class HourlyForecast(
    val hourLabel: String,
    val tempC: Int,
    val weatherCode: Int,
    val rainChance: Int,
)

data class DailyForecast(
    val dateIso: String,
    val dayLabel: String,
    val weatherCode: Int,
    val minC: Int,
    val maxC: Int,
    val rainChance: Int,
)

data class WeatherData(
    val city: WeatherCity,
    val tempC: Int,
    val feelsLikeC: Int,
    val humidity: Int,
    val windKmh: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val highC: Int,
    val lowC: Int,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val updatedAtLabel: String,
    val pm25: Double? = null,
    val aqi: Int? = null,
) {
    val conditionText: String
        get() = WeatherCodeMapper.labelVi(weatherCode)

    val shortSymbol: String
        get() = WeatherCodeMapper.emoji(weatherCode, isDay)

    val aqiLabelVi: String
        get() = when (val value = aqi) {
            null -> "Chưa rõ"
            in 0..50 -> "Tốt"
            in 51..100 -> "Trung bình"
            in 101..150 -> "Kém"
            in 151..200 -> "Xấu"
            else -> "Rất xấu"
        }

    fun pm25Label(): String = pm25?.let { String.format(java.util.Locale.US, "%.1f", it) } ?: "—"

    fun toJsonString(): String = JSONObject().apply {
        put("city", city.toJson())
        put("tempC", tempC)
        put("feelsLikeC", feelsLikeC)
        put("humidity", humidity)
        put("windKmh", windKmh)
        put("weatherCode", weatherCode)
        put("isDay", isDay)
        put("highC", highC)
        put("lowC", lowC)
        put("updatedAtLabel", updatedAtLabel)
        if (pm25 != null) put("pm25", pm25)
        if (aqi != null) put("aqi", aqi)
        put("hourly", JSONArray().apply {
            hourly.forEach {
                put(JSONObject().apply {
                    put("hourLabel", it.hourLabel)
                    put("tempC", it.tempC)
                    put("weatherCode", it.weatherCode)
                    put("rainChance", it.rainChance)
                })
            }
        })
        put("daily", JSONArray().apply {
            daily.forEach {
                put(JSONObject().apply {
                    put("dateIso", it.dateIso)
                    put("dayLabel", it.dayLabel)
                    put("weatherCode", it.weatherCode)
                    put("minC", it.minC)
                    put("maxC", it.maxC)
                    put("rainChance", it.rainChance)
                })
            }
        })
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): WeatherData? {
            if (raw.isNullOrBlank()) return null
            return try {
                val obj = JSONObject(raw)
                val cityObj = obj.getJSONObject("city")
                val city = WeatherCity.fromJson(cityObj.toString()) ?: return null
                val hourlyList = mutableListOf<HourlyForecast>()
                val hArr = obj.optJSONArray("hourly")
                if (hArr != null) {
                    for (i in 0 until hArr.length()) {
                        val h = hArr.getJSONObject(i)
                        hourlyList.add(
                            HourlyForecast(
                                hourLabel = h.optString("hourLabel"),
                                tempC = h.optInt("tempC"),
                                weatherCode = h.optInt("weatherCode"),
                                rainChance = h.optInt("rainChance"),
                            )
                        )
                    }
                }
                val dailyList = mutableListOf<DailyForecast>()
                val dArr = obj.optJSONArray("daily")
                if (dArr != null) {
                    for (i in 0 until dArr.length()) {
                        val d = dArr.getJSONObject(i)
                        dailyList.add(
                            DailyForecast(
                                dateIso = d.optString("dateIso"),
                                dayLabel = d.optString("dayLabel"),
                                weatherCode = d.optInt("weatherCode"),
                                minC = d.optInt("minC"),
                                maxC = d.optInt("maxC"),
                                rainChance = d.optInt("rainChance"),
                            )
                        )
                    }
                }
                WeatherData(
                    city = city,
                    tempC = obj.optInt("tempC"),
                    feelsLikeC = obj.optInt("feelsLikeC"),
                    humidity = obj.optInt("humidity"),
                    windKmh = obj.optInt("windKmh"),
                    weatherCode = obj.optInt("weatherCode"),
                    isDay = obj.optBoolean("isDay", true),
                    highC = obj.optInt("highC"),
                    lowC = obj.optInt("lowC"),
                    hourly = hourlyList,
                    daily = dailyList,
                    updatedAtLabel = obj.optString("updatedAtLabel"),
                    pm25 = if (obj.has("pm25") && !obj.isNull("pm25")) obj.optDouble("pm25") else null,
                    aqi = if (obj.has("aqi") && !obj.isNull("aqi")) obj.optInt("aqi") else null,
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

object WeatherCodeMapper {
    fun labelVi(code: Int): String = when (code) {
        0 -> "Trời quang"
        1 -> "Ít mây"
        2 -> "Mây rải rác"
        3 -> "Nhiều mây"
        45, 48 -> "Sương mù"
        51, 53, 55 -> "Mưa phùn"
        56, 57 -> "Mưa phùn lạnh"
        61 -> "Mưa nhỏ"
        63 -> "Mưa vừa"
        65 -> "Mưa to"
        66, 67 -> "Mưa lạnh"
        71, 73, 75, 77 -> "Tuyết rơi"
        80 -> "Mưa rào nhẹ"
        81 -> "Mưa rào vừa"
        82 -> "Mưa rào mạnh"
        85, 86 -> "Mưa tuyết"
        95 -> "Dông sét"
        96, 99 -> "Dông mưa đá"
        else -> "Có mây"
    }

    fun emoji(code: Int, isDay: Boolean = true): String = when (code) {
        0 -> if (isDay) "☀" else "☾"
        1, 2 -> if (isDay) "⛅" else "☁"
        3, 45, 48 -> "☁"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "☂"
        95, 96, 99 -> "⚡"
        else -> "☁"
    }
}
