package com.example.practice.network

import com.example.practice.model.Ticker
import retrofit2.http.GET
import retrofit2.http.Query

interface DolarApi {
    @GET("v1/tickers")
    suspend fun getTickers(
        @Query("currencies") currencies: String
    ): List<Ticker>

    @GET("v1/tickers-currencies")
    suspend fun getAvailableCurrencies(): List<String>
}