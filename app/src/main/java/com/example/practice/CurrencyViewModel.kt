package com.example.practice

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.model.CurrencyUiModel
import com.example.practice.network.CurrencyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(
    private val repository: CurrencyRepository
) : ViewModel() {

    // UI State
    var uiState by mutableStateOf<ExchangeUiState>(ExchangeUiState.Loading)
        private set

    // Selected Ticker State
    var selectedTicker by mutableStateOf<CurrencyUiModel?>(null)
        private set

    init {
        Log.i("AlexLog", "init")
        initialLoad()
    }

    private fun initialLoad() {
        viewModelScope.launch {
            uiState = ExchangeUiState.Loading

            // 1. Get available codes (uses internal fallback if API fails)
            val codes = repository.getCurrencyCodes()

            // 2. Fetch rates for those codes
            repository.getExchangeRates(codes)
                .onSuccess { rates ->
                    uiState = ExchangeUiState.Success(rates)
                    // Set default selection to MXN if available
                    selectedTicker = rates.find { it.code == "MXN" } ?: rates.firstOrNull()
                    Log.i("AlexLog", "$uiState")
                }
                .onFailure { error ->
                    Log.i("AlexLog", "onFailure")

                    uiState = ExchangeUiState.Error("Failed to fetch rates")
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
    }
}

sealed class ExchangeUiState {
    object Loading : ExchangeUiState()
    data class Success(val rates: List<CurrencyUiModel>) : ExchangeUiState()
    data class Error(val message: String) : ExchangeUiState()
}