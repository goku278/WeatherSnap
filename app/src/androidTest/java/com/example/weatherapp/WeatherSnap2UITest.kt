package com.example.weatherapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weatherapp.model.CitySuggestion
import com.example.weatherapp.view.WeatherSnap2
import com.example.weatherapp.view.WeatherUiState
import com.example.weatherapp.viewmodel.WeatherViewModel
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations

import org.mockito.kotlin.whenever
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class WeatherSnap2UITest {

    @get:Rule
    val composeRule = createComposeRule()

    @Mock
    lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun weatherTitle_isVisible() {

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Initial
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },
                onNavigateToSavedReports = {},
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithText(
                "WeatherSnap"
            )
            .assertExists()
    }

    @Test
    fun cityField_acceptsInput() {

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Initial
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },
                onNavigateToSavedReports = {},
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithTag(
                "city_input"
            )
            .performTextInput(
                "London"
            )

        composeRule
            .onNodeWithText(
                "London"
            )
            .assertExists()
    }

    @Test
    fun reportsButton_triggersNavigation() {

        var clicked = false

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Initial
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },

                onNavigateToSavedReports = {
                    clicked = true
                },

                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithTag(
                "reports_button"
            )
            .performClick()

        assertTrue(clicked)
    }

    @Test
    fun loadingState_showsProgress() {

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Loading
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },
                onNavigateToSavedReports = {},
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithText(
                "Loading weather data..."
            )
            .assertExists()
    }

    @Test
    fun errorState_showsRetryButton() {

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Error(
                        "Network Error"
                    )
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },
                onNavigateToSavedReports = {},
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithTag(
                "retry_button"
            )
            .assertExists()

        composeRule
            .onNodeWithText(
                "Network Error"
            )
            .assertExists()
    }

    @Test
    fun suggestionsState_showsSuggestions() {

        val suggestions = listOf(
            CitySuggestion(
                "London",
                51.5,
                -0.1,
                country = "England"
            )
        )

        whenever(viewModel.uiState)
            .thenReturn(
                MutableStateFlow(
                    WeatherUiState.Suggestions(
                        suggestions
                    )
                )
            )

        composeRule.setContent {

            WeatherSnap2(
                onNavigateToCreateReport = { _, _, _ -> },
                onNavigateToSavedReports = {},
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithText(
                "London"
            )
            .assertExists()
    }
}