package com.example.weatherapp.view

import com.example.weatherapp.model.WeatherReport


sealed class SavedReportsUiState {
    object Loading : SavedReportsUiState()
    data class Reports(val reports: List<WeatherReport>) : SavedReportsUiState()
    object Empty : SavedReportsUiState()
    data class Error(val message: String) : SavedReportsUiState()
}