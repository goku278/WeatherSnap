package com.example.weatherapp.viewmodel


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date
import javax.inject.Inject
import android.util.Log
import com.example.weatherapp.data.repository.ReportRepository
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.model.WeatherReport
import com.example.weatherapp.util.ImageCompressor
import com.example.weatherapp.util.TempFileManager
import com.example.weatherapp.view.CreateReportUiState

private const val TAG = "CreateReportViewModel"

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val weatherRepository: WeatherRepository,
    private val reportRepository: ReportRepository,
    private val imageCompressor: ImageCompressor,
    private val tempFileManager: TempFileManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    init {
        try {
            Log.d(TAG, "CreateReportViewModel init started")
            restoreState()

            // Get parameters from savedStateHandle
            val cityName = savedStateHandle.get<String>("cityName") ?: ""
            val latitude = getDoubleFromSavedState("latitude")
            val longitude = getDoubleFromSavedState("longitude")

            Log.d(TAG, "Parameters - cityName: $cityName, latitude: $latitude, longitude: $longitude")

            // Only load weather if we have valid coordinates and no data yet
            if (_uiState.value.cityName.isEmpty() && cityName.isNotBlank() && latitude != 0.0 && longitude != 0.0) {
                loadWeatherData(cityName, latitude, longitude)
            }

            // Check for captured image from camera
            val capturedImage = savedStateHandle.get<String>("captured_image")
            if (capturedImage != null && _uiState.value.capturedImagePath == null) {
                Log.d(TAG, "Found captured image: $capturedImage")
                val file = File(capturedImage)
                if (file.exists() && file.length() > 0) {
                    processCapturedImage(capturedImage)
                } else {
                    Log.e(TAG, "Captured image file does not exist or is empty")
                }
                savedStateHandle.remove<String>("captured_image")
            }

            Log.d(TAG, "CreateReportViewModel init completed")
        } catch (e: Exception) {
            Log.e(TAG, "Error in ViewModel init", e)
        }
    }

    private fun getDoubleFromSavedState(key: String): Double {
        return try {
            when (val value = savedStateHandle.get<Any>(key)) {
                is Double -> value
                is Float -> value.toDouble()
                is Int -> value.toDouble()
                is Long -> value.toDouble()
                is String -> value.toDoubleOrNull() ?: 0.0
                else -> {
                    Log.w(TAG, "Unexpected type for key $key: ${value?.javaClass}")
                    0.0
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting double for key $key", e)
            0.0
        }
    }

    private fun getIntFromSavedState(key: String): Int {
        return try {
            when (val value = savedStateHandle.get<Any>(key)) {
                is Int -> value
                is Long -> value.toInt()
                is Float -> value.toInt()
                is Double -> value.toInt()
                is String -> value.toIntOrNull() ?: 0
                else -> 0
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting int for key $key", e)
            0
        }
    }

    private fun getLongFromSavedState(key: String): Long {
        return try {
            when (val value = savedStateHandle.get<Any>(key)) {
                is Long -> value
                is Int -> value.toLong()
                is Float -> value.toLong()
                is Double -> value.toLong()
                is String -> value.toLongOrNull() ?: 0L
                else -> 0L
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting long for key $key", e)
            0L
        }
    }

    private fun restoreState() {
        try {
            _uiState.update {
                CreateReportUiState(
                    cityName = savedStateHandle.get("saved_cityName") ?: "",
                    temperature = getDoubleFromSavedState("saved_temperature"),
                    condition = savedStateHandle.get("saved_condition") ?: "",
                    humidity = getIntFromSavedState("saved_humidity"),
                    windSpeed = getDoubleFromSavedState("saved_windSpeed"),
                    pressure = getIntFromSavedState("saved_pressure"),
                    latitude = getDoubleFromSavedState("saved_latitude"),
                    longitude = getDoubleFromSavedState("saved_longitude"),
                    notes = savedStateHandle.get("saved_notes") ?: "",
                    capturedImagePath = savedStateHandle.get("saved_capturedImagePath"),
                    compressedImagePath = savedStateHandle.get("saved_compressedImagePath"),
                    originalSize = getLongFromSavedState("saved_originalSize"),
                    compressedSize = getLongFromSavedState("saved_compressedSize"),
                    isSaving = false,
                    isLoading = false,
                    isProcessingImage = false
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error restoring state", e)
        }
    }

    private fun saveState() {
        try {
            savedStateHandle.set("saved_cityName", _uiState.value.cityName)
            savedStateHandle.set("saved_temperature", _uiState.value.temperature)
            savedStateHandle.set("saved_condition", _uiState.value.condition)
            savedStateHandle.set("saved_humidity", _uiState.value.humidity)
            savedStateHandle.set("saved_windSpeed", _uiState.value.windSpeed)
            savedStateHandle.set("saved_pressure", _uiState.value.pressure)
            savedStateHandle.set("saved_latitude", _uiState.value.latitude)
            savedStateHandle.set("saved_longitude", _uiState.value.longitude)
            savedStateHandle.set("saved_notes", _uiState.value.notes)
            savedStateHandle.set("saved_capturedImagePath", _uiState.value.capturedImagePath)
            savedStateHandle.set("saved_compressedImagePath", _uiState.value.compressedImagePath)
            savedStateHandle.set("saved_originalSize", _uiState.value.originalSize)
            savedStateHandle.set("saved_compressedSize", _uiState.value.compressedSize)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving state", e)
        }
    }

    private fun loadWeatherData(cityName: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Loading weather data for $cityName")
                _uiState.update { it.copy(isLoading = true) }
                val weatherData = weatherRepository.getWeather(latitude, longitude, cityName)
                _uiState.update {
                    it.copy(
                        cityName = weatherData.cityName,
                        temperature = weatherData.temperature,
                        condition = weatherData.condition,
                        humidity = weatherData.humidity,
                        windSpeed = weatherData.windSpeed,
                        pressure = weatherData.pressure,
                        latitude = weatherData.latitude,
                        longitude = weatherData.longitude,
                        isLoading = false
                    )
                }
                saveState()
                Log.d(TAG, "Weather data loaded successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading weather data", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun processCapturedImage(imagePath: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Processing captured image: $imagePath")
                _uiState.update { it.copy(isProcessingImage = true) }

                // Compress the image
                val result = imageCompressor.compressImage(imagePath)

                Log.d(TAG, "Image compressed - Original size: ${result.originalSize}, Compressed size: ${result.compressedSize}")

                // Update state with image paths and sizes
                _uiState.update {
                    it.copy(
                        capturedImagePath = result.originalPath,
                        compressedImagePath = result.compressedPath,
                        originalSize = result.originalSize,
                        compressedSize = result.compressedSize,
                        isProcessingImage = false
                    )
                }
                saveState()
                Log.d(TAG, "Image processing completed successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error processing image", e)
                _uiState.update { it.copy(isProcessingImage = false) }
            }
        }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
        saveState()
    }

    fun saveReport(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            try {
                val state = _uiState.value
                Log.d(TAG, "Saving report for ${state.cityName}")

                val report = WeatherReport(
                    id = 0,
                    cityName = state.cityName,
                    temperature = state.temperature,
                    condition = state.condition,
                    humidity = state.humidity,
                    windSpeed = state.windSpeed,
                    pressure = state.pressure,
                    notes = state.notes,
                    originalImagePath = state.capturedImagePath ?: "",
                    compressedImagePath = state.compressedImagePath ?: "",
                    originalSize = state.originalSize,
                    compressedSize = state.compressedSize,
                    timestamp = Date()
                )

                reportRepository.saveReport(report)
                Log.d(TAG, "Report saved successfully")
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Error saving report", e)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}