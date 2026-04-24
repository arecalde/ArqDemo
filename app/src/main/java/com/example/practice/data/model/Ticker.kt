package com.example.practice.data.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Represents the exchange rate data for a specific currency pair (book).
 * Example JSON structure:
 * {
 * "ask": "18.4105000000",
 * "bid": "18.4069700000",
 * "book": "usdc_mxn",
 * "date": "2025-10-20T20:14:57.361483956"
 * }
 */
data class Ticker(
    @SerializedName("book")
    val book: String,

    @SerializedName("ask")
    val ask: String,

    @SerializedName("bid")
    val bid: String,

    @SerializedName("date")
    val date: String
) {
    /**
     * Extracts the target currency code from the book string.
     * Example: "usdc_mxn" -> "MXN"
     */
    val currencyCode: String
        get() = book.split("_").lastOrNull()?.uppercase() ?: ""

    /**
     * Calculates the mid-market exchange rate: (Ask + Bid) / 2.
     * Uses BigDecimal to maintain the 10-decimal precision provided by the API.
     */
    val midRate: BigDecimal
        get() {
            val askValue = ask.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val bidValue = bid.toBigDecimalOrNull() ?: BigDecimal.ZERO

            return if (askValue > BigDecimal.ZERO) {
                askValue.add(bidValue)
                    .divide(BigDecimal("2"), 10, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO
            }
        }

    /**
     * Extension-like helper to convert this data model to a UI-friendly model.
     */
    fun toUiModel(flag: String): CurrencyUiModel {
        return CurrencyUiModel(
            code = this.currencyCode,
            flag = flag,
            rate = this.midRate
        )
    }
}