package com.example.weatherapp.view

import com.example.weatherapp.model.CitySuggestion
import com.example.weatherapp.model.WeatherData


sealed class WeatherUiState {
    object Initial : WeatherUiState()
    object Loading : WeatherUiState()
    data class Suggestions(val suggestions: List<CitySuggestion>) : WeatherUiState()
    data class WeatherLoaded(val weatherData: WeatherData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}