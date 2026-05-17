package com.example.weatherapp.view

import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.model.CitySuggestion
import javax.inject.Inject

class SearchCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): List<CitySuggestion> {
        return if (query.length > 2) {
            repository.searchCities(query)
        } else {
            emptyList()
        }
    }
}