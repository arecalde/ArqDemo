package com.example.practice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
    isCurrencySelected: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text("0.00") }, // Placeholder will now stay visible
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            leadingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp),
                            onClick = { onClick?.invoke() }
                        )
                        .padding(4.dp)
                ) {
                    Text(flag, fontSize = 20.sp)
                    if (showDropDown) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Currency"
                        )
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        // The "Invisible Shield"
        // If no currency is selected, we cover the input area so they can't focus it,
        // but we leave the field looking perfectly normal.
        if (!isCurrencySelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = 80.dp) // Leave the leading icon (flag) reachable
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null // No ripple, so it doesn't look like a button
                    ) {
                        // Optional: Trigger the dropdown if they tap the empty field too
                        onClick?.invoke()
                    }
            )
        }
    }
}