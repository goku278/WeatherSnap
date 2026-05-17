package com.example.weatherapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith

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
                -0.1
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