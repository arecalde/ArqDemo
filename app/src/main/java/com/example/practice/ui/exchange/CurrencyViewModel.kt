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

    var isStaleData by mutableStateOf(false)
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
                    rate = null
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

        fetchJob?.cancel()

        fetchJob = viewModelScope.launch {
            isRefreshing = true
            // We don't clear transientErrorMessage here to avoid flickering stale warnings 
            // while we are attempting to refresh.

            repository.getExchangeRates(listOf(currentCode))
                .onSuccess { rates ->
                    isRefreshing = false
                    isStaleData = false
                    transientErrorMessage = null
                    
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
                    onComplete?.invoke()
                }
                .onFailure {
                    isRefreshing = false
                    
                    if (uiState !is ExchangeUiState.Success) {
                        uiState = ExchangeUiState.Error("No internet connection. Please retry.")
                    } else {
                        if (selectedTicker?.rate != null) {
                            isStaleData = true
                            transientErrorMessage = "Connection lost. Using older rates for calculation."
                        } else {
                            transientErrorMessage = "Could not fetch rates. Calculation unavailable."
                        }
                        onComplete?.invoke()
                    }
                }
        }
    }

    fun updateSelection(currency: CurrencyUiModel) {
        selectedTicker = currency
        usdcAmount = ""
        targetAmount = ""
        isStaleData = false
        transientErrorMessage = null
        fetchRates()
    }

    fun onUsdcChange(newValue: String) {
        usdcAmount = newValue
        // 1. Calculate immediately with existing (potentially stale) rate for responsiveness
        calculateTargetFromUsdc()
        
        // 2. Try to refresh the rate in the background
        fetchRates {
            // 3. Recalculate once we know the refresh result (success or failure/stale)
            calculateTargetFromUsdc()
        }
    }

    fun onTargetChange(newValue: String) {
        targetAmount = newValue
        // 1. Calculate immediately
        calculateUsdcFromTarget()
        
        // 2. Refresh
        fetchRates {
            // 3. Recalculate
            calculateUsdcFromTarget()
        }
    }

    // --- Private Calculation Helpers ---

    private fun calculateTargetFromUsdc() {
        val ticker = selectedTicker
        val rate = ticker?.rate
        
        if (rate == null) {
            if (usdcAmount.isNotEmpty() && !isRefreshing) {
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
            if (targetAmount.isNotEmpty() && !isRefreshing) {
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
