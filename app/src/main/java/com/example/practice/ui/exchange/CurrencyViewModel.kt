package com.example.practice.ui.exchange

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.model.CurrencyUiModel
import com.example.practice.data.repository.CurrencyRepository
import com.example.practice.util.getFlag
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
        initialLoad()
    }

    private fun initialLoad() {
        viewModelScope.launch {
            uiState = ExchangeUiState.Loading
            val codes = repository.getCurrencyCodes()
            
            val initialModels = codes.map { code ->
                CurrencyUiModel(
                    code = code,
                    flag = getFlag(code),
                    rate = null // Start with null rate
                )
            }
            uiState = ExchangeUiState.Success(initialModels)
        }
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
     * Fetches exchange rates for ONLY the currently selected currency.
     */
    fun fetchRates(onComplete: (() -> Unit)? = null) {
        val currentCode = selectedTicker?.code ?: return

        // Cancel existing job to avoid race conditions during rapid typing
        fetchJob?.cancel()

        fetchJob = viewModelScope.launch {
            isRefreshing = true
            transientErrorMessage = null

            repository.getExchangeRates(listOf(currentCode))
                .onSuccess { rates ->
                    rates.firstOrNull()?.let { freshRate ->
                        selectedTicker = freshRate
                        
                        val currentState = uiState
                        if (currentState is ExchangeUiState.Success) {
                            val updatedList = currentState.rates.map {
                                if (it.code == freshRate.code) freshRate else it
                            }
                            uiState = ExchangeUiState.Success(updatedList)
                        }
                    }

                    isRefreshing = false
                    onComplete?.invoke()
                }
                .onFailure {
                    isRefreshing = false
                    if (uiState !is ExchangeUiState.Success) {
                        uiState = ExchangeUiState.Error("No internet connection. Please retry.")
                    } else {
                        transientErrorMessage = "Could not fetch latest rates. Calculation might be unavailable."
                        onComplete?.invoke()
                    }
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
        // Clear amounts when changing currency to avoid showing stale calculations with null rates
        usdcAmount = ""
        targetAmount = ""
        fetchRates {
            // Nothing to calculate yet as amounts are empty
        }
    }

    fun onUsdcChange(newValue: String) {
        usdcAmount = newValue
        if (selectedTicker?.rate == null) {
            fetchRates { calculateTargetFromUsdc() }
        } else {
            if (!isSwapped) {
                fetchRates { calculateTargetFromUsdc() }
            } else {
                calculateTargetFromUsdc()
            }
        }
    }

    fun onTargetChange(newValue: String) {
        targetAmount = newValue
        if (selectedTicker?.rate == null) {
            fetchRates { calculateUsdcFromTarget() }
        } else {
            if (isSwapped) {
                fetchRates { calculateUsdcFromTarget() }
            } else {
                calculateUsdcFromTarget()
            }
        }
    }

    // --- Private Calculation Helpers ---

    private fun calculateTargetFromUsdc() {
        val ticker = selectedTicker
        val rate = ticker?.rate
        
        if (rate == null) {
            if (usdcAmount.isNotEmpty()) {
                transientErrorMessage = "Exchange rate unavailable for ${ticker?.code ?: "selection"}"
            }
            targetAmount = ""
            return
        }

        targetAmount = if (usdcAmount.isNotEmpty()) {
            usdcAmount.toBigDecimalOrNull()
                ?.multiply(rate)
                ?.setScale(2, RoundingMode.HALF_UP)
                ?.toPlainString() ?: ""
        } else {
            ""
        }
    }

    private fun calculateUsdcFromTarget() {
        val ticker = selectedTicker
        val rate = ticker?.rate

        if (rate == null || rate <= BigDecimal.ZERO) {
            if (targetAmount.isNotEmpty()) {
                transientErrorMessage = "Exchange rate unavailable for ${ticker?.code ?: "selection"}"
            }
            usdcAmount = ""
            return
        }

        usdcAmount = if (targetAmount.isNotEmpty()) {
            targetAmount.toBigDecimalOrNull()
                ?.divide(rate, 2, RoundingMode.HALF_UP)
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
