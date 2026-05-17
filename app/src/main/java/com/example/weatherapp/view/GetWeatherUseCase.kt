package com.example.weatherapp.view

import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.model.WeatherData
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): WeatherData {
        return repository.getWeather(latitude, longitude)
    }
}