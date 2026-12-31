package com.titaniumultra.launcher.system

import com.titaniumultra.launcher.data.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class WeatherService {

    suspend fun fetchWeatherForCity(city: String): WeatherSnapshot = withContext(Dispatchers.IO) {
        val cleanCity = city.trim().ifEmpty { "Ciudad de México" }
        try {
            val encoded = URLEncoder.encode(cleanCity, "UTF-8")
            val geoJson = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=es&format=json")
            val results = JSONObject(geoJson).optJSONArray("results")
            if (results == null || results.length() == 0) {
                return@withContext WeatherSnapshot(city = cleanCity, conditionText = "Ciudad no encontrada", isLive = false)
            }
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val resolvedName = first.optString("name", cleanCity)

            val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,apparent_temperature,weather_code" +
                "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
            val weatherJson = JSONObject(httpGet(forecastUrl))
            val current = weatherJson.getJSONObject("current")
            val daily = weatherJson.getJSONObject("daily")

            val temp = current.getDouble("temperature_2m").roundToInt()
            val feels = current.getDouble("apparent_temperature").roundToInt()
            val code = current.getInt("weather_code")
            val high = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt()
            val low = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt()
            val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            WeatherSnapshot(
                city = resolvedName,
                temperatureC = temp,
                feelsLikeC = feels,
                highC = high,
                lowC = low,
                conditionText = describeWmoCode(code),
                weatherCode = code,
                isLive = true,
                updatedAtLabel = "Act. $timeLabel"
            )
        } catch (_: Exception) {
            WeatherSnapshot(
                city = cleanCity,
                temperatureC = 22,
                feelsLikeC = 21,
                highC = 26,
                lowC = 14,
                conditionText = "Modo sin conexión",
                weatherCode = 1,
                isLive = false,
                updatedAtLabel = "Offline"
            )
        }
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("User-Agent", "TitaniumUltraLauncher/1.0")
        }
        return try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        61, 63, 65 -> "Lluvia"
        71, 73, 75 -> "Nieve"
        80, 81, 82 -> "Chubascos"
        95, 96, 99 -> "Tormenta"
        else -> "Clima estable"
    }
}
