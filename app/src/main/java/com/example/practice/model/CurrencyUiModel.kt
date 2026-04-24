package com.example.practice.model

import java.math.BigDecimal

data class CurrencyUiModel(
    val code: String,
    val flag: String,
    val rate: BigDecimal
)