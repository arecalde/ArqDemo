package com.example.practice.util

import android.util.Log
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException

private const val DEFAULT_TIMEOUT_MILLIS = 5000L

suspend fun <T> safeApiCall(
    timeoutMillis: Long = 5000L,
    block: suspend () -> T
): Result<T> {
    return runCatching {
        withTimeout(timeoutMillis) {
            block()
        }
    }.onFailure { e ->
        when (e) {
            is java.net.UnknownHostException -> Log.e("API", "No Internet Connection")
            is kotlinx.coroutines.TimeoutCancellationException -> Log.e("API", "High Latency - Timeout")
            else -> Log.e("API", "General Error: ${e.message}")
        }
    }
}

fun getFlag(code: String): String {
    return mapOf(
        "MXN" to "🇲🇽",
        "ARS" to "🇦🇷",
        "BRL" to "🇧🇷",
        "COP" to "🇨🇴",
        "USD" to "🇺🇸",
        "EUR" to "🇪🇺"
    )[code.uppercase()] ?: "🏳️" // Fallback to a neutral flag
}
