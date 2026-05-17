package com.example.weatherapp.view

data class CreateReportUiState(
    val cityName: String = "",
    val temperature: Double = 0.0,
    val condition: String = "",
    val humidity: Int = 0,
    val windSpeed: Double = 0.0,
    val pressure: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val notes: String = "",
    val capturedImagePath: String? = null,
    val compressedImagePath: String? = null,
    val originalSize: Long = 0,
    val compressedSize: Long = 0,
    val isSaving: Boolean = false,
    val isLoading: Boolean = false,
    val isProcessingImage: Boolean = false,
    val error: String = ""
)