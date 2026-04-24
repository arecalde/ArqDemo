package com.example.practice.util

import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException

private const val DEFAULT_TIMEOUT_MILLIS = 5000L

suspend fun <T> safeApiCall(
    timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
    block: suspend () -> T
): Result<T> {
    return runCatching {
        withTimeout(timeoutMillis) {
            block()
        }
    }.onFailure {
        if (it is kotlinx.coroutines.TimeoutCancellationException) {
            // Log as a timeout specifically
            println("Request timed out after $timeoutMillis ms")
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
