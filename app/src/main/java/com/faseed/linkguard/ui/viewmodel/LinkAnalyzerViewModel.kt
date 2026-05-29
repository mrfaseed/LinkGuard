package com.faseed.linkguard.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faseed.linkguard.data.model.LinkReport
import com.faseed.linkguard.data.repository.LinkAnalyzerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state representing all possible screen states.
 */
sealed class UiState {
    /** Initial state — no scan performed yet. */
    data object Idle : UiState()

    /** Scan in progress. */
    data object Loading : UiState()

    /** Scan completed successfully. */
    data class Success(val report: LinkReport) : UiState()

    /** Scan failed with an error. */
    data class Error(val message: String) : UiState()
}

/**
 * ViewModel managing the link analysis UI state and user interactions.
 */
class LinkAnalyzerViewModel : ViewModel() {

    private val repository = LinkAnalyzerRepository()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    /**
     * Updates the URL input field value.
     */
    fun onUrlChange(url: String) {
        _urlInput.value = url
    }

    /**
     * Initiates a URL scan. Validates input, transitions to loading state,
     * performs analysis, and emits success or error state.
     */
    fun scanUrl() {
        val url = _urlInput.value.trim()
        if (url.isBlank()) {
            _uiState.value = UiState.Error("Please enter a URL to analyze")
            return
        }

        _uiState.value = UiState.Loading

        viewModelScope.launch {
            val result = repository.analyzeUrl(url)
            _uiState.value = result.fold(
                onSuccess = { report -> UiState.Success(report) },
                onFailure = { error ->
                    val message = when {
                        error.message?.contains("UnknownHost", ignoreCase = true) == true ->
                            "Could not resolve host. Check the URL and your internet connection."
                        error.message?.contains("timeout", ignoreCase = true) == true ->
                            "Request timed out. The server may be unreachable."
                        error.message?.contains("Connect", ignoreCase = true) == true ->
                            "Connection failed. Check your internet connection."
                        else -> error.message ?: "An unexpected error occurred"
                    }
                    UiState.Error(message)
                }
            )
        }
    }

    /**
     * Resets the screen to idle state and clears input.
     */
    fun reset() {
        _urlInput.value = ""
        _uiState.value = UiState.Idle
    }
}
