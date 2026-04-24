package com.example.practice.network

import com.example.practice.model.CurrencyUiModel
import com.example.practice.util.getFlag
import com.example.practice.util.safeApiCall

class CurrencyRepository(private val api: DolarApi) {

    private val mockCodes = listOf("MXN", "ARS", "BRL", "COP")

    /**
     * Attempts to fetch codes with a 3-second timeout.
     * Returns mock data if the API fails or times out.
     */
    suspend fun getCurrencyCodes(): List<String> {
        val result = safeApiCall(timeoutMillis = 1000L) {
            api.getAvailableCurrencies()
        }

        return result.getOrDefault(mockCodes)
    }

    /**
     * Fetches rates with a 5-second timeout.
     */
    suspend fun getExchangeRates(codes: List<String>): Result<List<CurrencyUiModel>> {
        val query = codes.joinToString(",")

        return safeApiCall {
            val tickers = api.getTickers(query)
            tickers.map { it.toUiModel(getFlag(it.currencyCode)) }
        }
    }
}