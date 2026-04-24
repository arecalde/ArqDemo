package com.example.practice

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.practice.model.CurrencyUiModel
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
        isRefreshing = viewModel.isRefreshing,
        transientErrorMessage = viewModel.transientErrorMessage,
        showSheet = showSheet,
        onShowSheetChange = { showSheet = it },
        onUsdcChange = viewModel::onUsdcChange,
        onTargetChange = viewModel::onTargetChange,
        onCurrencySelected = viewModel::updateSelection,
        onRetry = viewModel::fetchRates
    )
}

@Composable
fun CurrencyExchangeContent(
    uiState: ExchangeUiState,
    selectedTicker: CurrencyUiModel?,
    usdcAmount: String,
    targetAmount: String,
    isRefreshing: Boolean,
    transientErrorMessage: String?,
    showSheet: Boolean,
    onShowSheetChange: (Boolean) -> Unit,
    onUsdcChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onCurrencySelected: (CurrencyUiModel) -> Unit,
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
                symbol = selectedTicker?.code ?: ""
            )

            CurrencyInput(
                value = usdcAmount,
                onValueChange = onUsdcChange,
                label = "USDc",
                flag = "🇺🇸"
            )

            ExchangeDirection()

            CurrencyInput(
                value = targetAmount,
                onValueChange = onTargetChange,
                label = selectedTicker?.code ?: "Select",
                flag = selectedTicker?.flag ?: "❓",
                showDropDown = true,
                isCurrencySelected = selectedTicker != null,
                onClick = { onShowSheetChange(true) }
            )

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
            is ExchangeUiState.Error -> FullScreenError(message = uiState.message, onRetry = onRetry)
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
            isRefreshing = false,
            transientErrorMessage = null,
            showSheet = false,
            onShowSheetChange = {},
            onUsdcChange = {},
            onTargetChange = {},
            onCurrencySelected = {},
            onRetry = {}
        )
    }
}
