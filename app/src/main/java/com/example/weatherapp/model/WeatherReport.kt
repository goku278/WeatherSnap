package com.example.weatherapp.model

import java.util.Date

data class WeatherReport(
    val id: Long,
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Int,
    val notes: String,
    val originalImagePath: String,
    val compressedImagePath: String,
    val originalSize: Long,
    val compressedSize: Long,
    val timestamp: Date
)