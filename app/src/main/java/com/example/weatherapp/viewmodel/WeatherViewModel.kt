package com.example.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.CitySuggestion
import com.example.weatherapp.view.GetWeatherUseCase
import com.example.weatherapp.view.SearchCityUseCase
import com.example.weatherapp.view.WeatherUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val searchCityUseCase: SearchCityUseCase,
    private val getWeatherUseCase: GetWeatherUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Initial)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    
    private var lastSelectedCity: CitySuggestion? = null
    
    fun searchCities(query: String) {
        if (query.length <= 2) {
            _uiState.value = WeatherUiState.Initial
            return
        }
        
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val suggestions = searchCityUseCase(query)
                if (suggestions.isEmpty()) {
                    _uiState.value = WeatherUiState.Error("No cities found")
                } else {
                    _uiState.value = WeatherUiState.Suggestions(suggestions)
                }
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error("Failed to search cities: ${e.message}")
            }
        }
    }
    
    fun selectCity(citySuggestion: CitySuggestion) {
        lastSelectedCity = citySuggestion
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val weatherData = getWeatherUseCase(
                    citySuggestion.latitude,
                    citySuggestion.longitude
                )
                val completeWeatherData = weatherData.copy(
                    cityName = citySuggestion.name
                )
                _uiState.value = WeatherUiState.WeatherLoaded(completeWeatherData)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error("Failed to fetch weather: ${e.message}")
            }
        }
    }
    
    fun getLastSelectedCity(): CitySuggestion? = lastSelectedCity
}