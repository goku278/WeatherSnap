package com.example.weatherapp

import com.example.weatherapp.data.repository.ReportRepository
import com.example.weatherapp.model.WeatherReport
import com.example.weatherapp.view.SavedReportsUiState
import com.example.weatherapp.viewmodel.SavedReportsViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SavedReportsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var reportRepository: ReportRepository

    private lateinit var viewModel: SavedReportsViewModel

    @Before
    fun setup() {
        reportRepository = mock()
    }

    private fun createViewModel() {
        viewModel = SavedReportsViewModel(
            reportRepository
        )
    }

    @Test
    fun `initial state should be Loading`() = runTest {

        whenever(
            reportRepository.getAllReports()
        ).thenReturn(
            emptyFlow()
        )

        createViewModel()

        assertTrue(
            viewModel.uiState.value
                    is SavedReportsUiState.Loading
        )
    }

    @Test
    fun `should emit Reports state when repository returns reports`() =
        runTest {

            val reports = listOf(
                WeatherReport(
                    id = 1,
                    cityName = "London",
                    temperature = 24.0,
                    condition = "Cloudy",
                    humidity = 60,
                    windSpeed = 4.5,
                    pressure = 1000,
                    notes = "Good weather",
                    originalImagePath = "",
                    compressedImagePath = "",
                    originalSize = 0,
                    compressedSize = 0,
                    timestamp = Date()
                )
            )

            whenever(
                reportRepository.getAllReports()
            ).thenReturn(
                flowOf(reports)
            )

            createViewModel()

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is SavedReportsUiState.Reports
            )

            assertEquals(
                reports,
                (state as SavedReportsUiState.Reports)
                    .reports
            )
        }

    @Test
    fun `should emit Empty state when repository returns empty list`() =
        runTest {

            whenever(
                reportRepository.getAllReports()
            ).thenReturn(
                flowOf(emptyList())
            )

            createViewModel()

            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value
                        is SavedReportsUiState.Empty
            )
        }

    @Test
    fun `should emit Error state when repository throws exception`() =
        runTest {

            whenever(
                reportRepository.getAllReports()
            ).thenReturn(
                flow {
                    throw RuntimeException(
                        "Database error"
                    )
                }
            )

            createViewModel()

            advanceUntilIdle()

            val state =
                viewModel.uiState.value

            assertTrue(
                state is SavedReportsUiState.Error
            )

            assertEquals(
                "Database error",
                (state as SavedReportsUiState.Error)
                    .message
            )
        }

    @Test
    fun `refresh should reload reports`() =
        runTest {

            val reports = listOf(
                WeatherReport(
                    id = 1,
                    cityName = "Paris",
                    temperature = 22.0,
                    condition = "Sunny",
                    humidity = 55,
                    windSpeed = 2.0,
                    pressure = 1005,
                    notes = "Nice day",
                    originalImagePath = "",
                    compressedImagePath = "",
                    originalSize = 0,
                    compressedSize = 0,
                    timestamp = Date()
                )
            )

            whenever(
                reportRepository.getAllReports()
            ).thenReturn(
                flowOf(reports)
            )

            createViewModel()

            viewModel.refresh()

            advanceUntilIdle()

            verify(
                reportRepository,
                times(2)
            ).getAllReports()

            assertTrue(
                viewModel.uiState.value
                        is SavedReportsUiState.Reports
            )
        }
}