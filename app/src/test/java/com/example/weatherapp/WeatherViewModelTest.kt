package com.example.weatherapp

import com.example.weatherapp.model.CitySuggestion
import com.example.weatherapp.model.WeatherData
import com.example.weatherapp.view.GetWeatherUseCase
import com.example.weatherapp.view.SearchCityUseCase
import com.example.weatherapp.view.WeatherUiState
import com.example.weatherapp.viewmodel.WeatherViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class WeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var searchCityUseCase: SearchCityUseCase
    private lateinit var getWeatherUseCase: GetWeatherUseCase

    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        searchCityUseCase = mock()
        getWeatherUseCase = mock()

        viewModel = WeatherViewModel(
            searchCityUseCase,
            getWeatherUseCase
        )
    }

    @Test
    fun `initial state should be Initial`() {

        assertTrue(
            viewModel.uiState.value
                    is WeatherUiState.Initial
        )
    }

    @Test
    fun `search with less than 3 chars should return Initial`() =
        runTest {

            viewModel.searchCities("Lo")

            assertTrue(
                viewModel.uiState.value
                        is WeatherUiState.Initial
            )
        }

    @Test
    fun `search should emit Suggestions when cities found`() =
        runTest {

            val suggestions = listOf(
                CitySuggestion(
                    name = "London",
                    latitude = 51.5,
                    longitude = -0.1,
                    country = "England"
                )
            )

            whenever(
                searchCityUseCase.invoke(
                    "London"
                )
            ).thenReturn(
                suggestions
            )

            viewModel.searchCities(
                "London"
            )

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is WeatherUiState.Suggestions
            )

            assertEquals(
                suggestions,
                (state as WeatherUiState.Suggestions)
                    .suggestions
            )
        }

    @Test
    fun `search should emit Error when no city found`() =
        runTest {

            whenever(
                searchCityUseCase.invoke(
                    "xyz"
                )
            ).thenReturn(
                emptyList()
            )

            viewModel.searchCities(
                "xyz"
            )

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is WeatherUiState.Error
            )

            assertEquals(
                "No cities found",
                (state as WeatherUiState.Error)
                    .message
            )
        }

    @Test
    fun `search should emit Error on exception`() =
        runTest {

            whenever(
                searchCityUseCase.invoke(
                    "London"
                )
            ).thenThrow(
                RuntimeException(
                    "Network error"
                )
            )

            viewModel.searchCities(
                "London"
            )

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is WeatherUiState.Error
            )

            assertEquals(
                "Failed to search cities: Network error",
                (state as WeatherUiState.Error)
                    .message
            )
        }

    @Test
    fun `selectCity should emit WeatherLoaded`() =
        runTest {

            val city =
                CitySuggestion(
                    name = "London",
                    latitude = 51.5,
                    longitude = -0.1,
                    country = "England"
                )

            val weather =
                WeatherData(
                    cityName = "",
                    temperature = 22.0,
                    condition = "Cloudy",
                    humidity = 65,
                    windSpeed = 5.0,
                    pressure = 1000,
                    latitude = 51.5,
                    longitude = -0.1
                )

            whenever(
                getWeatherUseCase.invoke(
                    51.5,
                    -0.1
                )
            ).thenReturn(
                weather
            )

            viewModel.selectCity(city)

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is WeatherUiState.WeatherLoaded
            )

            assertEquals(
                "London",
                (state as WeatherUiState.WeatherLoaded)
                    .weatherData
                    .cityName
            )
        }

    @Test
    fun `selectCity should emit Error when weather fails`() =
        runTest {

            val city =
                CitySuggestion(
                    name = "London",
                    latitude = 51.5,
                    longitude = -0.1,
                    country = "England"
                )

            whenever(
                getWeatherUseCase.invoke(
                    51.5,
                    -0.1
                )
            ).thenThrow(
                RuntimeException(
                    "API error"
                )
            )

            viewModel.selectCity(city)

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is WeatherUiState.Error
            )

            assertEquals(
                "Failed to fetch weather: API error",
                (state as WeatherUiState.Error)
                    .message
            )
        }

    @Test
    fun `getLastSelectedCity should return selected city`() =
        runTest {

            val city =
                CitySuggestion(
                    name = "London",
                    latitude = 51.5,
                    longitude = -0.1,
                    country = "England"
                )

            whenever(
                getWeatherUseCase.invoke(
                    any(),
                    any()
                )
            ).thenReturn(
                WeatherData(
                    cityName = "",
                    temperature = 22.0,
                    condition = "Cloudy",
                    humidity = 60,
                    windSpeed = 4.0,
                    pressure = 1000,
                    latitude = 51.5,
                    longitude = -0.1
                )
            )

            viewModel.selectCity(city)

            advanceUntilIdle()

            assertEquals(
                city,
                viewModel.getLastSelectedCity()
            )
        }
}