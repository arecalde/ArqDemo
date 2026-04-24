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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Use the rate from the selected ticker if available
        ExchangeHeader(exchangeRate = selected?.rate?.toDouble() ?: 0.0, symbol = selected?.code ?: "")

        // USDc Input Field (Top)
        CurrencyInput(
            value = viewModel.usdcAmount,
            onValueChange = { viewModel.onUsdcChange(it) },
            label = "USDc",
            flag = "🇺🇸"
        )

        ExchangeDirection()

        // Target Currency Input Field (Bottom)
        CurrencyInput(
            value = viewModel.targetAmount,
            onValueChange = { viewModel.onTargetChange(it) },
            label = selected?.code ?: "Select",
            flag = selected?.flag ?: "❓",
            showDropDown = true,
            // Keep it normal visually, but disable typing until selected
            isCurrencySelected = selected != null,
            onClick = { showSheet = true }
        )

        if (selected == null) {
            Text(
                text = "Please select a currency to start exchanging",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }

    // Modal Bottom Sheet Integration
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
