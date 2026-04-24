package com.example.practice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CurrencyInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    flag: String,
    showDropDown: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    // We wrap the TextField in a Box to intercept clicks if it's a dropdown
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            leadingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.then(
                        if (onClick != null) Modifier.clickable { onClick() } else Modifier
                    )
                ) {
                    Text(flag, fontSize = 20.sp, modifier = Modifier.padding(start = 8.dp))
                    if (showDropDown) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            readOnly = onClick != null && value.isEmpty()
        )

        // Transparent overlay to ensure the whole field is clickable for selection
        if (onClick != null && value.isEmpty()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { onClick() }
            )
        }
    }
}
