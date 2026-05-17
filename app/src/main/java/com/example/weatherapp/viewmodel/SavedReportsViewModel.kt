package com.example.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repository.ReportRepository
import com.example.weatherapp.view.SavedReportsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<SavedReportsUiState>(SavedReportsUiState.Loading)
    val uiState: StateFlow<SavedReportsUiState> = _uiState.asStateFlow()
    
    init {
        loadReports()
    }
    
    private fun loadReports() {
        viewModelScope.launch {
            reportRepository.getAllReports()
                .catch { e ->
                    _uiState.value = SavedReportsUiState.Error(e.message ?: "Unknown error")
                }
                .collect { reports ->
                    _uiState.value = if (reports.isEmpty()) {
                        SavedReportsUiState.Empty
                    } else {
                        SavedReportsUiState.Reports(reports)
                    }
                }
        }
    }
    
    fun refresh() {
        loadReports()
    }
}