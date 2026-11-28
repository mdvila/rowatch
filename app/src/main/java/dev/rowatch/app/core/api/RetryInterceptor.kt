package dev.rowatch.app.core.api

import okhttp3.Interceptor
import okhttp3.Response
import java.io.InterruptedIOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Backoff for Roblox rate limits: retries 429/5xx with exponential delay + jitter,
 * honoring Retry-After when present. All requests we make are idempotent reads
 * (the POSTs are batch lookups), so retrying is safe.
 */
@Singleton
class RetryInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var response = chain.proceed(chain.request())
        var attempt = 0
        while ((response.code == 429 || response.code in 500..599) && attempt < MAX_RETRIES) {
            val retryAfterMs = response.header("Retry-After")?.toLongOrNull()?.times(1000)
            response.close()
            val delayMs = (retryAfterMs ?: ((BASE_DELAY_MS shl attempt) + Random.nextLong(JITTER_MS)))
                .coerceAtMost(MAX_DELAY_MS)
            try {
                Thread.sleep(delayMs)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                throw InterruptedIOException("retry backoff interrupted")
            }
            attempt++
            response = chain.proceed(chain.request())
        }
        return response
    }

    private companion object {
        const val MAX_RETRIES = 3
        const val BASE_DELAY_MS = 1000L
        const val JITTER_MS = 500L
        const val MAX_DELAY_MS = 15_000L
    }
}
