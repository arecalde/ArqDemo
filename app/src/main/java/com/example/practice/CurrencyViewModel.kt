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

    var usdcAmount by mutableStateOf("")
    var targetAmount by mutableStateOf("")
    var selectedTicker by mutableStateOf<CurrencyUiModel?>(null)
        private set

    var uiState by mutableStateOf<ExchangeUiState>(ExchangeUiState.Loading)
        private set

    init {
        fetchRates()
    }

    /**
     * Centralized function to fetch or refresh rates.
     * The Repository handles the 5-second logic internally.
     */
    private fun fetchRates(onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            val codes = repository.getCurrencyCodes()
            repository.getExchangeRates(codes)
                .onSuccess { rates ->
                    uiState = ExchangeUiState.Success(rates)

                    // Update our current selection with the latest rate from the API
                    selectedTicker?.let { current ->
                        rates.find { it.code == current.code }?.let { freshRate ->
                            selectedTicker = freshRate
                        }
                    }
                    onComplete?.invoke()
                }
                .onFailure {
                    uiState = ExchangeUiState.Error("Connectivity issue")
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
        // When changing currency, ensure we have the freshest rate
        fetchRates {
            onUsdcChange(usdcAmount)
        }
    }

    fun onUsdcChange(newValue: String) {
        usdcAmount = newValue

        // Refresh rates on every typing interaction (Repository will throttle to 5s)
        fetchRates {
            val ticker = selectedTicker
            targetAmount = if (ticker != null && usdcAmount.isNotEmpty()) {
                usdcAmount.toBigDecimalOrNull()
                    ?.multiply(ticker.rate)
                    ?.setScale(2, RoundingMode.HALF_UP)
                    ?.toPlainString() ?: ""
            } else {
                ""
            }
        }
    }

    fun onTargetChange(newValue: String) {
        targetAmount = newValue

        fetchRates {
            val ticker = selectedTicker
            if (ticker != null && targetAmount.isNotEmpty() && ticker.rate > BigDecimal.ZERO) {
                usdcAmount = targetAmount.toBigDecimalOrNull()
                    ?.divide(ticker.rate, 2, RoundingMode.HALF_UP)
                    ?.toPlainString() ?: ""
            } else {
                usdcAmount = ""
            }
        }
    }
}

sealed class ExchangeUiState {
    object Loading : ExchangeUiState()
    data class Success(val rates: List<CurrencyUiModel>) : ExchangeUiState()
    data class Error(val message: String) : ExchangeUiState()
}