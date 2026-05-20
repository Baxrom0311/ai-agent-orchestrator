package com.kitobxon.app.data.api

import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds `Authorization: Bearer <token>` to every outgoing request when a token
 * is available. Skips requests that already carry an Authorization header (e.g.
 * the refresh call uses its own credentials) or carry the [SKIP_AUTH_HEADER]
 * opt-out marker.
 *
 * Reads the access token from a non-blocking [TokenCache] (fed by
 * [com.kitobxon.app.KitobxonApp] on startup) so we never block an OkHttp
 * dispatcher thread on a DataStore read.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenCache: TokenCache,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (original.header("Authorization") != null || original.header(SKIP_AUTH_HEADER) != null) {
            val cleaned = original.newBuilder().removeHeader(SKIP_AUTH_HEADER).build()
            return chain.proceed(cleaned)
        }

        val token = tokenCache.current
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            original
        }
        return chain.proceed(request)
    }

    companion object {
        const val SKIP_AUTH_HEADER = "X-Skip-Auth"
    }
}
