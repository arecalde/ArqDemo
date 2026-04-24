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
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(
    private val repository: CurrencyRepository
) : ViewModel() {

    // UI States
    var usdcAmount by mutableStateOf("")
    var targetAmount by mutableStateOf("")

    // Default to nothing (null)
    var selectedTicker by mutableStateOf<CurrencyUiModel?>(null)
        private set

    var uiState by mutableStateOf<ExchangeUiState>(ExchangeUiState.Loading)
        private set

    init {
        fetchInitialRates()
    }

    private fun fetchInitialRates() {
        viewModelScope.launch {
            val codes = repository.getCurrencyCodes()
            repository.getExchangeRates(codes)
                .onSuccess { rates ->
                    uiState = ExchangeUiState.Success(rates)
                    // We purposefully do NOT set a default here
                }
                .onFailure {
                    uiState = ExchangeUiState.Error("Connectivity issue")
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
        // Trigger a recalculation based on the current USDc input
        onUsdcChange(usdcAmount)
    }

    fun onUsdcChange(newValue: String) {
        usdcAmount = newValue
        val ticker = selectedTicker
        if (ticker != null && newValue.isNotEmpty()) {
            targetAmount = newValue.toBigDecimalOrNull()
                ?.multiply(ticker.rate)
                ?.setScale(2, RoundingMode.HALF_UP)
                ?.toPlainString() ?: ""
        } else {
            targetAmount = ""
        }
    }

    fun onTargetChange(newValue: String) {
        targetAmount = newValue
        val ticker = selectedTicker
        if (ticker != null && newValue.isNotEmpty() && ticker.rate > BigDecimal.ZERO) {
            usdcAmount = newValue.toBigDecimalOrNull()
                ?.divide(ticker.rate, 2, RoundingMode.HALF_UP)
                ?.toPlainString() ?: ""
        } else {
            usdcAmount = ""
        }
    }
}

sealed class ExchangeUiState {
    object Loading : ExchangeUiState()
    data class Success(val rates: List<CurrencyUiModel>) : ExchangeUiState()
    data class Error(val message: String) : ExchangeUiState()
}