package com.example.practice.ui.exchange

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.practice.ui.common.CurrencyInput
import com.example.practice.ui.common.FullScreenError
import com.example.practice.ui.common.FullScreenLoading
import com.example.practice.ui.common.StatusHint
import com.example.practice.data.model.CurrencyUiModel
import java.math.BigDecimal

@Composable
fun CurrencyExchangeScreen(
    modifier: Modifier = Modifier,
    viewModel: CurrencyViewModel = hiltViewModel()
) {
    var showSheet by remember { mutableStateOf(false) }

    CurrencyExchangeContent(
        modifier = modifier,
        uiState = viewModel.uiState,
        selectedTicker = viewModel.selectedTicker,
        usdcAmount = viewModel.usdcAmount,
        targetAmount = viewModel.targetAmount,
        isSwapped = viewModel.isSwapped,
        isRefreshing = viewModel.isRefreshing,
        isStaleData = viewModel.isStaleData,
        transientErrorMessage = viewModel.transientErrorMessage,
        showSheet = showSheet,
        onShowSheetChange = { showSheet = it },
        onUsdcChange = viewModel::onUsdcChange,
        onTargetChange = viewModel::onTargetChange,
        onCurrencySelected = viewModel::updateSelection,
        onSwap = viewModel::swapCurrencies,
        onRetry = viewModel::fetchRates
    )
}

@Composable
fun CurrencyExchangeContent(
    uiState: ExchangeUiState,
    selectedTicker: CurrencyUiModel?,
    usdcAmount: String,
    targetAmount: String,
    isSwapped: Boolean,
    isRefreshing: Boolean,
    isStaleData: Boolean,
    transientErrorMessage: String?,
    showSheet: Boolean,
    onShowSheetChange: (Boolean) -> Unit,
    onUsdcChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onCurrencySelected: (CurrencyUiModel) -> Unit,
    onSwap: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ExchangeHeader(
                exchangeRate = selectedTicker?.rate?.toDouble() ?: 0.0,
                symbol = selectedTicker?.code ?: "",
                isStale = isStaleData
            )

            val usdcInput = @Composable {
                CurrencyInput(
                    value = usdcAmount,
                    onValueChange = onUsdcChange,
                    label = "USDc",
                    flag = "🇺🇸"
                )
            }

            val targetInput = @Composable {
                CurrencyInput(
                    value = targetAmount,
                    onValueChange = onTargetChange,
                    label = selectedTicker?.code ?: "Select",
                    flag = selectedTicker?.flag ?: "❓",
                    showDropDown = true,
                    isCurrencySelected = selectedTicker != null,
                    onClick = { onShowSheetChange(true) }
                )
            }

            if (isSwapped) {
                targetInput()
                ExchangeDirection(onClick = onSwap)
                usdcInput()
            } else {
                usdcInput()
                ExchangeDirection(onClick = onSwap)
                targetInput()
            }

            if (selectedTicker == null && uiState is ExchangeUiState.Success) {
                StatusHint("Please select a currency to start exchanging")
            }

            transientErrorMessage?.let { msg ->
                StatusHint(msg, isError = true)
            }
        }

        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }

        when (uiState) {
            is ExchangeUiState.Loading -> FullScreenLoading()
            is ExchangeUiState.Error -> FullScreenError(
                message = uiState.message,
                onRetry = onRetry
            )
            is ExchangeUiState.Success -> { /* Content shown in Column */ }
        }
    }

    if (showSheet && uiState is ExchangeUiState.Success) {
        CurrencySelectorSheet(
            currencies = uiState.rates,
            selectedCurrencyCode = selectedTicker?.code ?: "",
            onCurrencySelected = {
                onCurrencySelected(it)
                onShowSheetChange(false)
            },
            onDismiss = { onShowSheetChange(false) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CurrencyExchangeContentPreview() {
    val mockRates = listOf(
        CurrencyUiModel("EUR", "🇪🇺", BigDecimal("0.92")),
        CurrencyUiModel("GBP", "🇬🇧", BigDecimal("0.78")),
        CurrencyUiModel("JPY", "🇯🇵", BigDecimal("150.45"))
    )
    
    MaterialTheme {
        CurrencyExchangeContent(
            uiState = ExchangeUiState.Success(mockRates),
            selectedTicker = mockRates[0],
            usdcAmount = "100",
            targetAmount = "92.00",
            isSwapped = false,
            isRefreshing = false,
            isStaleData = true,
            transientErrorMessage = "Stale data warning",
            showSheet = false,
            onShowSheetChange = {},
            onUsdcChange = {},
            onTargetChange = {},
            onCurrencySelected = {},
            onSwap = {},
            onRetry = {}
        )
    }
}
