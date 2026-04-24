package com.example.practice

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
@Composable
fun CurrencyExchangeScreen(modifier: Modifier = Modifier) {
    val viewModel: CurrencyViewModel = hiltViewModel()
    val uiState = viewModel.uiState
    val selected = viewModel.selectedTicker

    var showSheet by remember { mutableStateOf(false) }

    // Use a Box to layer the loading indicator over the content
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Header
            ExchangeHeader(
                exchangeRate = selected?.rate?.toDouble() ?: 0.0,
                symbol = selected?.code ?: ""
            )

            // USDc Input
            CurrencyInput(
                value = viewModel.usdcAmount,
                onValueChange = { viewModel.onUsdcChange(it) },
                label = "USDc",
                flag = "🇺🇸"
            )

            ExchangeDirection()

            // Target Currency Input
            CurrencyInput(
                value = viewModel.targetAmount,
                onValueChange = { viewModel.onTargetChange(it) },
                label = selected?.code ?: "Select",
                flag = selected?.flag ?: "❓",
                showDropDown = true,
                isCurrencySelected = selected != null,
                onClick = { showSheet = true }
            )

            // Status Messages
            if (selected == null && uiState is ExchangeUiState.Success) {
                StatusHint("Please select a currency to start exchanging")
            }

            // Transient Error (Offline but has cache)
            viewModel.transientErrorMessage?.let { msg ->
                StatusHint(msg, isError = true)
            }
        }

        // 1. High Latency Indicator (Linear Progress at the very top)
        if (viewModel.isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }

        // 2. Full Screen Error / Initial Loading Handling
        when (uiState) {
            is ExchangeUiState.Loading -> {
                FullScreenLoading()
            }
            is ExchangeUiState.Error -> {
                FullScreenError(message = uiState.message) {
                    viewModel.fetchRates()
                }
            }
            is ExchangeUiState.Success -> { /* Content shown above */ }
        }
    }

    // Selector Sheet
    if (showSheet && uiState is ExchangeUiState.Success) {
        CurrencySelectorSheet(
            currencies = uiState.rates,
            selectedCurrencyCode = selected?.code ?: "",
            onCurrencySelected = { newCurrency ->
                viewModel.updateSelection(newCurrency)
                showSheet = false
            },
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
private fun ExchangeHeader(exchangeRate: Double, symbol: String) {
    Text(
        text = "Exchange calculator",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )

    if (exchangeRate > 0) {
        Text(
            text = "1 USDc = $exchangeRate $symbol",
            color = Color(0xFF4CAF50),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    } else {
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ExchangeDirection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFE8F5E9), // Light green background
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "To",
                tint = Color(0xFF4CAF50), // Success green
                modifier = Modifier
                    .padding(8.dp)
                    .size(16.dp)
            )
        }
    }
}
