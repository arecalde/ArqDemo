package com.example.practice

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyExchangeScreen(modifier: Modifier = Modifier) {
    val viewModel: CurrencyViewModel = hiltViewModel()

    // State for amounts
    var usdcAmount by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }

    // Mock exchange rate: 1 USDc = 18.4097 MXN
    val exchangeRate = 18.4097

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Exchange calculator",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "1 USDc = $exchangeRate MXN",
            color = Color(0xFF4CAF50), // Success green
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // USDc Input Field
        OutlinedTextField(
            value = usdcAmount,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
                    usdcAmount = newValue
                    // Update target amount automatically
                    targetAmount = if (newValue.isNotEmpty()) {
                        String.format("%.2f", newValue.toDouble() * exchangeRate)
                    } else ""
                }
            },
            label = { Text("USDc") },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            leadingIcon = { Text("🇺🇸", fontSize = 20.sp, modifier = Modifier.padding(start = 8.dp)) },
            shape = MaterialTheme.shapes.medium
        )

        // Swap/Direction Icon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Exchange Direction",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // Target Currency Input Field (MXN)
        OutlinedTextField(
            value = targetAmount,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
                    targetAmount = newValue
                    // Update USDc amount automatically
                    usdcAmount = if (newValue.isNotEmpty()) {
                        String.format("%.2f", newValue.toDouble() / exchangeRate)
                    } else ""
                }
            },
            label = { Text("MXN") },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            leadingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🇲🇽", fontSize = 20.sp, modifier = Modifier.padding(start = 8.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            },
            shape = MaterialTheme.shapes.medium
        )
    }
}