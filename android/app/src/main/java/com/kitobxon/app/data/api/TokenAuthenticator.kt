package com.kitobxon.app.data.api

import com.google.gson.Gson
import com.kitobxon.app.data.api.dto.RefreshRequest
import com.kitobxon.app.data.api.dto.TokenDto
import com.kitobxon.app.data.local.TokenStore
import com.kitobxon.app.di.RefreshClient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Route
import okhttp3.Authenticator
import okhttp3.Response

/**
 * Refreshes the access token on 401 responses by calling /auth/refresh with the
 * stored refresh token. If refresh also fails we wipe credentials so the UI
 * layer can react and bounce the user to the login screen.
 *
 * Concurrency: simultaneous 401s from multiple in-flight requests are
 * coalesced. Only the first request to enter [authenticate] performs the
 * refresh; the rest see the freshly stored access token via [lastSavedAccess]
 * (or the persisted store) and simply retry with it. This prevents the
 * backend's refresh-token rotation from invalidating sibling 401 retries.
 *
 * Uses a bare OkHttpClient (no AuthInterceptor) to avoid recursive 401 handling.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val gson: Gson,
    @RefreshClient private val refreshClient: OkHttpClient,
    private val baseUrlProvider: BaseUrlProvider,
) : Authenticator {

    private val refreshMutex = Mutex()

    @Volatile
    private var lastSavedAccess: String? = null

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.endsWith("/auth/refresh")) return null
        if (responseCount(response) >= 2) return null

        // The token used by the failing request, e.g. "Bearer abc..."
        val failedToken = response.request.header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()

        return runBlocking {
            refreshMutex.withLock {
                // 1) If another concurrent 401 already refreshed the token,
                //    the value in the store will differ from the one that
                //    just failed — retry with the new one without refreshing
                //    again.
                val current = tokenStore.accessToken()
                if (!current.isNullOrBlank() && current != failedToken) {
                    return@withLock retryWith(response, current)
                }

                // 2) Same token still in store — perform the refresh ourselves.
                val refresh = tokenStore.refreshToken() ?: return@withLock null
                val newToken = fetchNewToken(refresh) ?: run {
                    tokenStore.clear()
                    lastSavedAccess = null
                    return@withLock null
                }
                lastSavedAccess = newToken
                retryWith(response, newToken)
            }
        }
    }

    private fun retryWith(response: Response, token: String): Request =
        response.request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

    private suspend fun fetchNewToken(refresh: String): String? {
        val body = gson.toJson(RefreshRequest(refresh))
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(baseUrlProvider.url + "auth/refresh")
            .post(body)
            .header(AuthInterceptor.SKIP_AUTH_HEADER, "1")
            .build()

        return runCatching {
            refreshClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val tokens = gson.fromJson(resp.body?.string(), TokenDto::class.java)
                    ?: return@use null
                tokenStore.save(tokens.accessToken, tokens.refreshToken)
                tokens.accessToken
            }
        }.getOrNull()
    }

    private fun responseCount(response: Response): Int {
        var current: Response? = response.priorResponse
        var count = 1
        while (current != null) {
            count++
            current = current.priorResponse
        }
        return count
    }
}

/**
 * Holder for the API base URL — keeps the authenticator decoupled from
 * BuildConfig (makes it testable from MockWebServer).
 */
@Singleton
class BaseUrlProvider(val url: String)
