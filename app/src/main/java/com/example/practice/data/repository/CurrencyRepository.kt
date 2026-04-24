package com.example.practice.data.repository

import com.example.practice.data.model.CurrencyUiModel
import com.example.practice.data.network.DolarApi
import com.example.practice.util.getFlag
import com.example.practice.util.safeApiCall
import javax.inject.Inject

class CurrencyRepository @Inject constructor(private val api: DolarApi) {
        private val mockCodes = listOf("MXN", "ARS", "BRL", "COP")

        // Cache: Maps "MXN,ARS" query string to Pair(Data, Timestamp)
        private var cache: MutableMap<String, Pair<List<CurrencyUiModel>, Long>> = mutableMapOf()
        private val cacheExpiryMs = 5000L

        suspend fun getExchangeRates(codes: List<String>): Result<List<CurrencyUiModel>> {
            val query = codes.sorted().joinToString(",") // Sort to keep cache keys consistent
            val currentTime = System.currentTimeMillis()

            // Check if we have a valid cache entry
            val cachedEntry = cache[query]
            if (cachedEntry != null && (currentTime - cachedEntry.second) < cacheExpiryMs) {
                println("Loading rates from cache (Freshness: ${(currentTime - cachedEntry.second)}ms)")
                return Result.success(cachedEntry.first)
            }

            // Otherwise, fetch from network
            return safeApiCall(timeoutMillis = 5000L) {
                val tickers = api.getTickers(query)
                val uiModels = tickers.map { ticker ->
                    ticker.toUiModel(flag = getFlag(ticker.currencyCode))
                }

                // Update cache
                cache[query] = Pair(uiModels, currentTime)
                uiModels
            }
        }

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

}