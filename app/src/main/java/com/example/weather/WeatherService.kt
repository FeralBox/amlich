package com.example.weather

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Fetches live weather forecast and city search results using Open-Meteo
 * (free, zero API key required). Also supports device last-known coarse location.
 */
object WeatherService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun fetchForecast(city: WeatherCity): Result<WeatherData> = withContext(Dispatchers.IO) {
        runCatching {
            val url = buildString {
                append("https://api.open-meteo.com/v1/forecast")
                append("?latitude=").append(city.latitude)
                append("&longitude=").append(city.longitude)
                append("&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m")
                append("&hourly=temperature_2m,weather_code,precipitation_probability")
                append("&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
                append("&timezone=auto&forecast_days=7")
            }

            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty response")
            }

            val root = JSONObject(body)
            val current = root.getJSONObject("current")
            val currentTimeStr = current.optString("time", "") // e.g. 2026-12-23T14:00

            val tempC = current.optDouble("temperature_2m").roundToInt()
            val feelsLikeC = current.optDouble("apparent_temperature").roundToInt()
            val humidity = current.optInt("relative_humidity_2m")
            val windKmh = current.optDouble("wind_speed_10m").roundToInt()
            val weatherCode = current.optInt("weather_code")
            val isDay = current.optInt("is_day", 1) == 1

            // Hourly (next 12 entries from current hour)
            val hourlyObj = root.getJSONObject("hourly")
            val hTimes = hourlyObj.getJSONArray("time")
            val hTemps = hourlyObj.getJSONArray("temperature_2m")
            val hCodes = hourlyObj.getJSONArray("weather_code")
            val hRain = hourlyObj.optJSONArray("precipitation_probability")

            val currentHourPrefix = if (currentTimeStr.length >= 13) currentTimeStr.substring(0, 13) else ""
            var startIndex = 0
            for (i in 0 until hTimes.length()) {
                if (hTimes.getString(i).startsWith(currentHourPrefix)) {
                    startIndex = i
                    break
                }
            }
            val hourlyList = mutableListOf<HourlyForecast>()
            val maxH = (startIndex + 12).coerceAtMost(hTimes.length())
            for (i in startIndex until maxH) {
                val timeStr = hTimes.getString(i)
                val label = if (i == startIndex) "Bây giờ" else timeStr.substringAfter("T", timeStr).take(5)
                hourlyList.add(
                    HourlyForecast(
                        hourLabel = label,
                        tempC = hTemps.getDouble(i).roundToInt(),
                        weatherCode = hCodes.getInt(i),
                        rainChance = hRain?.optInt(i, 0) ?: 0,
                    )
                )
            }

            // Daily (7 days)
            val dailyObj = root.getJSONObject("daily")
            val dDates = dailyObj.getJSONArray("time")
            val dCodes = dailyObj.getJSONArray("weather_code")
            val dMax = dailyObj.getJSONArray("temperature_2m_max")
            val dMin = dailyObj.getJSONArray("temperature_2m_min")
            val dRain = dailyObj.optJSONArray("precipitation_probability_max")

            val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val weekdayLabels = arrayOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")

            val dailyList = mutableListOf<DailyForecast>()
            for (i in 0 until dDates.length()) {
                val iso = dDates.getString(i)
                val dayLabel = if (i == 0) {
                    "Hôm nay"
                } else {
                    try {
                        val parsed = isoFormat.parse(iso)
                        val cal = Calendar.getInstance()
                        if (parsed != null) cal.time = parsed
                        weekdayLabels[cal.get(Calendar.DAY_OF_WEEK) - 1]
                    } catch (_: Exception) {
                        iso.takeLast(5)
                    }
                }
                dailyList.add(
                    DailyForecast(
                        dateIso = iso,
                        dayLabel = dayLabel,
                        weatherCode = dCodes.getInt(i),
                        minC = dMin.getDouble(i).roundToInt(),
                        maxC = dMax.getDouble(i).roundToInt(),
                        rainChance = dRain?.optInt(i, 0) ?: 0,
                    )
                )
            }

            val updatedAt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val airQuality = fetchAirQuality(city)

            WeatherData(
                city = city,
                tempC = tempC,
                feelsLikeC = feelsLikeC,
                humidity = humidity,
                windKmh = windKmh,
                weatherCode = weatherCode,
                isDay = isDay,
                highC = dailyList.firstOrNull()?.maxC ?: tempC,
                lowC = dailyList.firstOrNull()?.minC ?: tempC,
                hourly = hourlyList,
                daily = dailyList,
                updatedAtLabel = updatedAt,
                pm25 = airQuality?.first,
                aqi = airQuality?.second,
            )
        }
    }

    private fun fetchAirQuality(city: WeatherCity): Pair<Double?, Int?>? {
        return try {
            val url = buildString {
                append("https://air-quality-api.open-meteo.com/v1/air-quality")
                append("?latitude=").append(city.latitude)
                append("&longitude=").append(city.longitude)
                append("&current=pm2_5,us_aqi")
                append("&timezone=auto")
            }
            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string() ?: return null
            }
            val root = JSONObject(body)
            val current = root.optJSONObject("current") ?: return null
            val pm25 = if (current.has("pm2_5") && !current.isNull("pm2_5")) {
                current.optDouble("pm2_5")
            } else {
                null
            }
            val aqi = if (current.has("us_aqi") && !current.isNull("us_aqi")) {
                current.optInt("us_aqi")
            } else {
                null
            }
            pm25 to aqi
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchCities(query: String): List<WeatherCity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=vi&format=json"
            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                resp.body?.string() ?: return@runCatching emptyList()
            }
            val root = JSONObject(body)
            val results = root.optJSONArray("results") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val admin = item.optString("admin1", "")
                    val country = item.optString("country", "")
                    val region = listOf(admin, country).filter { it.isNotBlank() }.joinToString(", ")
                    add(
                        WeatherCity(
                            name = item.getString("name"),
                            region = region,
                            latitude = item.getDouble("latitude"),
                            longitude = item.getDouble("longitude"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    fun readLastKnownCity(context: Context): WeatherCity? {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER,
                LocationManager.GPS_PROVIDER,
            )
            val best = providers.mapNotNull { provider ->
                try {
                    lm.getLastKnownLocation(provider)
                } catch (_: SecurityException) {
                    null
                }
            }.maxByOrNull { it.time } ?: return null

            WeatherCity(
                name = "Vị trí hiện tại",
                region = "%.2f, %.2f".format(best.latitude, best.longitude),
                latitude = best.latitude,
                longitude = best.longitude,
            )
        } catch (_: Exception) {
            null
        }
    }
}
