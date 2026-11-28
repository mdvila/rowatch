package dev.rowatch.app.core.api

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Roblox rejects unauthenticated POSTs with 403 + an `x-csrf-token` response header;
 * retrying with that token as a request header succeeds (verified live 2026-07-21).
 * The token is cached across requests and refreshed whenever the server sends a new one.
 */
@Singleton
class CsrfInterceptor @Inject constructor() : Interceptor {

    @Volatile
    private var token: String? = null

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        token?.let { request = request.newBuilder().header(HEADER, it).build() }

        var response = chain.proceed(request)
        val fresh = response.header(HEADER)
        if (fresh != null) {
            token = fresh
            if (response.code == 403) {
                response.close()
                response = chain.proceed(request.newBuilder().header(HEADER, fresh).build())
                response.header(HEADER)?.let { token = it }
            }
        }
        return response
    }

    private companion object {
        const val HEADER = "x-csrf-token"
    }
}
