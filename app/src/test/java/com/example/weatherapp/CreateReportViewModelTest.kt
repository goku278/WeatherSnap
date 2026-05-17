package com.example.weatherapp

import androidx.lifecycle.SavedStateHandle
import com.example.weatherapp.data.repository.ReportRepository
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.model.WeatherData
import com.example.weatherapp.util.ImageCompressor
import com.example.weatherapp.util.TempFileManager
import com.example.weatherapp.viewmodel.CreateReportViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CreateReportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var weatherRepository: WeatherRepository
    private lateinit var reportRepository: ReportRepository
    private lateinit var imageCompressor: ImageCompressor
    private lateinit var tempFileManager: TempFileManager

    private lateinit var viewModel: CreateReportViewModel

    @Before
    fun setup() {

        savedStateHandle = SavedStateHandle()

        weatherRepository = mock()
        reportRepository = mock()
        imageCompressor = mock()
        tempFileManager = mock()
    }

    private fun createViewModel() {

        viewModel = CreateReportViewModel(
            savedStateHandle,
            weatherRepository,
            reportRepository,
            imageCompressor,
            tempFileManager
        )
    }

    @Test
    fun `updateNotes should update state`() = runTest {

        createViewModel()

        viewModel.updateNotes("Test note")

        assertEquals(
            "Test note",
            viewModel.uiState.value.notes
        )
    }

    @Test
    fun `init should load weather data`() = runTest {

        savedStateHandle["cityName"] = "London"
        savedStateHandle["latitude"] = 51.5
        savedStateHandle["longitude"] = -0.1

        whenever(
            weatherRepository.getWeather(
                51.5,
                -0.1,
                "London"
            )
        ).thenReturn(
            WeatherData(
                cityName = "London",
                temperature = 22.0,
                condition = "Cloudy",
                humidity = 70,
                windSpeed = 5.0,
                pressure = 1000,
                latitude = 51.5,
                longitude = -0.1
            )
        )

        createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            "London",
            state.cityName
        )

        assertEquals(
            22.0,
            state.temperature,
            0.0
        )

        assertEquals(
            "Cloudy",
            state.condition
        )
    }

    @Test
    fun `processCapturedImage should update image state`() = runTest {

        val compressionResult =
            ImageCompressor.CompressionResult(
                originalPath = "/original.jpg",
                compressedPath = "/compressed.jpg",
                originalSize = 5000,
                compressedSize = 1000
            )

        whenever(
            imageCompressor.compressImage(
                "/original.jpg"
            )
        ).thenReturn(
            compressionResult
        )

        createViewModel()

        viewModel.processCapturedImage(
            "/original.jpg"
        )

        advanceUntilIdle()

        val state =
            viewModel.uiState.value

        assertEquals(
            "/original.jpg",
            state.capturedImagePath
        )

        assertEquals(
            "/compressed.jpg",
            state.compressedImagePath
        )

        assertEquals(
            5000,
            state.originalSize
        )

        assertEquals(
            1000,
            state.compressedSize
        )
    }

    @Test
    fun `saveReport should save report and invoke callback`() =
        runTest {

            createViewModel()

            viewModel.updateNotes(
                "Weather notes"
            )

            var callbackCalled = false

            viewModel.saveReport {

                callbackCalled = true
            }

            advanceUntilIdle()

            verify(
                reportRepository
            ).saveReport(any())

            assertTrue(
                callbackCalled
            )
        }

    @Test
    fun `saveReport should reset saving state after failure`() =
        runTest {

            whenever(
                reportRepository.saveReport(any())
            ).thenThrow(
                RuntimeException()
            )

            createViewModel()

            viewModel.saveReport {}

            advanceUntilIdle()

            assertFalse(
                viewModel.uiState
                    .value
                    .isSaving
            )
        }
}