package com.example.weatherapp.data.repository


import com.example.weatherapp.data.remote.GeocodingApi
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.model.CitySuggestion
import com.example.weatherapp.model.WeatherData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi
) {
    // Cache for city suggestions
    private val citySuggestionsCache = mutableMapOf<String, List<CitySuggestion>>()

    suspend fun searchCities(query: String): List<CitySuggestion> {
        // Check cache first
        citySuggestionsCache[query.lowercase()]?.let {
            return it
        }

        // Fetch from API
        val response = geocodingApi.searchCities(query)
        val suggestions = response.results?.map { result ->
            CitySuggestion(
                name = "${result.name}, ${result.country}",
                latitude = result.latitude,
                longitude = result.longitude,
                country = result.country
            )
        } ?: emptyList()

        // Cache the results
        if (suggestions.isNotEmpty()) {
            citySuggestionsCache[query.lowercase()] = suggestions
        }
        return suggestions
    }

    suspend fun getWeather(latitude: Double, longitude: Double, cityName: String = ""): WeatherData {
        // Make the API call with proper parameters
        val response = weatherApi.getCurrentWeather(
            latitude = latitude,
            longitude = longitude,
            currentWeather = true,
            hourly = "temperature_2m",
            timezone = "auto"
        )

        // Extract weather data from response
        var temperature = 0.0
        var windSpeed = 0.0
        var weatherCode = 0
        var humidity = 0
        var pressure = 0

        // Try to get data from current_weather field first
        if (response.currentWeather != null) {
            temperature = response.currentWeather.temperature
            windSpeed = response.currentWeather.windspeed
            weatherCode = response.currentWeather.weatherCode
            humidity = response.currentWeather.humidity ?: 0
            pressure = response.currentWeather.pressure ?: 0
        }

        // If no data in current_weather, try the current field (v2 API)
        if (temperature == 0.0 && response.current != null) {
            temperature = response.current.temperature
            windSpeed = response.current.wind_speed
            weatherCode = response.current.weather_code
            humidity = response.current.relative_humidity ?: 0
            pressure = response.current.pressure_msl?.toInt() ?: 0
        }

        // If still no data, use hourly data
        if (temperature == 0.0 && response.hourly != null && response.hourly.temperature_2m.isNotEmpty()) {
            temperature = response.hourly.temperature_2m[0]
            if (response.hourly.wind_speed_10m.isNotEmpty()) {
                windSpeed = response.hourly.wind_speed_10m[0]
            }
            if (response.hourly.relative_humidity_2m.isNotEmpty()) {
                humidity = response.hourly.relative_humidity_2m[0]
            }
            if (response.hourly.pressure_msl.isNotEmpty()) {
                pressure = response.hourly.pressure_msl[0].toInt()
            }
        }

        return WeatherData(
            cityName = cityName,
            temperature = temperature,
            condition = getWeatherCondition(weatherCode),
            humidity = humidity,
            windSpeed = windSpeed,
            pressure = if (pressure > 0) pressure else 1013, // Default pressure if not available
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun getWeatherCondition(weatherCode: Int): String {
        return when (weatherCode) {
            0 -> "Clear sky"
            1, 2, 3 -> "Partly cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rain"
            71, 73, 75 -> "Snow"
            80, 81, 82 -> "Rain showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Unknown"
        }
    }
}