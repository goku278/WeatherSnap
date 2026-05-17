package com.example.weatherapp.model

data class WeatherData(
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Int,
    val latitude: Double,
    val longitude: Double
)