package com.example.practice.ui.exchange

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ExchangeHeader(exchangeRate: Double, symbol: String, isStale: Boolean = false) {
    Text(
        text = "Exchange calculator",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )

    if (exchangeRate > 0) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "1 USDc = $exchangeRate $symbol",
                color = if (isStale) Color.Gray else Color(0xFF4CAF50),
                style = MaterialTheme.typography.bodyMedium
            )
            if (isStale) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Stale data",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    } else {
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ExchangeDirection(onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFE8F5E9), // Light green background
            modifier = Modifier
                .size(32.dp)
                .clickable { onClick() }
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Swap currencies",
                tint = Color(0xFF4CAF50), // Success green
                modifier = Modifier
                    .padding(8.dp)
                    .size(16.dp)
            )
        }
    }
}
