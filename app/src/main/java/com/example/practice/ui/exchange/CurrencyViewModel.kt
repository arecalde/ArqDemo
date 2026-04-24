package com.example.practice.ui.exchange

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.model.CurrencyUiModel
import com.example.practice.data.repository.CurrencyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.Job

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

    var isSwapped by mutableStateOf(false)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    var transientErrorMessage by mutableStateOf<String?>(null)
        private set

    private var fetchJob: Job? = null

    init {
        fetchRates()
    }

    fun swapCurrencies() {
        isSwapped = !isSwapped
        if (isSwapped) {
            calculateUsdcFromTarget()
        } else {
            calculateTargetFromUsdc()
        }
    }

    /**
     * Fetches exchange rates with specialized handling for latency and errors.
     */
    fun fetchRates(onComplete: (() -> Unit)? = null) {
        // Cancel existing job to avoid race conditions during rapid typing
        fetchJob?.cancel()

        fetchJob = viewModelScope.launch {
            isRefreshing = true
            transientErrorMessage = null

            val codes = repository.getCurrencyCodes()
            repository.getExchangeRates(codes)
                .onSuccess { rates ->
                    uiState = ExchangeUiState.Success(rates)

                    // Sync the fresh rate to the current selection
                    selectedTicker?.let { current ->
                        rates.find { it.code == current.code }?.let { freshRate ->
                            selectedTicker = freshRate
                        }
                    }

                    isRefreshing = false
                    onComplete?.invoke()
                }
                .onFailure {
                    isRefreshing = false

                    // If we have NO data, show a hard error screen
                    if (uiState !is ExchangeUiState.Success) {
                        uiState = ExchangeUiState.Error("No internet connection. Please retry.")
                    } else {
                        // If we have data but refresh failed, show a transient warning
                        transientErrorMessage = "Connection lost. Using older rates."
                        onComplete?.invoke() // Proceed with old rates so UI doesn't hang
                    }
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
        fetchRates {
            calculateTargetFromUsdc()
        }
    }

    fun onUsdcChange(newValue: String) {
        usdcAmount = newValue
        fetchRates {
            calculateTargetFromUsdc()
        }
    }

    fun onTargetChange(newValue: String) {
        targetAmount = newValue
        fetchRates {
            calculateUsdcFromTarget()
        }
    }

    // --- Private Calculation Helpers ---

    private fun calculateTargetFromUsdc() {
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

    private fun calculateUsdcFromTarget() {
        val ticker = selectedTicker
        usdcAmount = if (ticker != null && targetAmount.isNotEmpty() && ticker.rate > BigDecimal.ZERO) {
            targetAmount.toBigDecimalOrNull()
                ?.divide(ticker.rate, 2, RoundingMode.HALF_UP)
                ?.toPlainString() ?: ""
        } else {
            ""
        }
    }
}

sealed class ExchangeUiState {
    object Loading : ExchangeUiState()
    data class Success(val rates: List<CurrencyUiModel>) : ExchangeUiState()
    data class Error(val message: String) : ExchangeUiState()
}