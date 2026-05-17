package com.example.weatherapp.view

sealed class CameraUiState {
    object Loading : CameraUiState()
    object Ready : CameraUiState()
    data class Error(val message: String) : CameraUiState()
}