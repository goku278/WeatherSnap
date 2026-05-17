package com.example.weatherapp.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather? = null,
    val hourly: HourlyWeather? = null,
    @SerializedName("current")
    val current: CurrentWeatherData? = null
)

data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double,
    val winddirection: Double,
    val pressure: Int? = null,
    val humidity: Int? = null,
    @SerializedName("weathercode")
    val weatherCode: Int
)

data class CurrentWeatherData(
    val temperature: Double,
    val wind_speed: Double,
    val wind_direction: Double,
    val pressure_msl: Double? = null,
    val relative_humidity: Int? = null,
    val weather_code: Int
)

data class HourlyWeather(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val relative_humidity_2m: List<Int>,
    val wind_speed_10m: List<Double>,
    val pressure_msl: List<Double>
)