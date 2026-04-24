package com.example.practice.data.network

import com.example.practice.data.model.Ticker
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