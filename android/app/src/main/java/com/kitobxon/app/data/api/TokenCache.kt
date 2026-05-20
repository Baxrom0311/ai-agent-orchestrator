package com.kitobxon.app.data.api

import com.kitobxon.app.data.local.TokenStore
import com.kitobxon.app.di.ApplicationScope
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Lock-free, in-memory mirror of the latest persisted access token.
 *
 * Why this exists: the previous [AuthInterceptor] implementation called
 * `runBlocking { tokenStore.accessToken() }` on every outgoing request,
 * blocking an OkHttp dispatcher thread on a DataStore read. Under bursty
 * traffic that throttles concurrency. This cache is fed once at app start
 * by collecting [TokenStore.accessTokenFlow] on a background scope, and is
 * read non-blockingly via the volatile [current] field.
 *
 * The cache is a strict optimization on top of [TokenStore]: any code path
 * that needs strong consistency (refresh, login, logout) still talks to the
 * store directly. Reads on this object only need eventual consistency — a
 * stale token gets a 401 which the [TokenAuthenticator] will recover from.
 */
@Singleton
class TokenCache @Inject constructor(
    private val tokenStore: TokenStore,
    @ApplicationScope private val scope: CoroutineScope,
) {
    @Volatile
    private var token: String? = null

    private var collector: Job? = null

    /** Latest known access token, or null when unauthenticated. */
    val current: String? get() = token

    /**
     * Begins mirroring [TokenStore.accessTokenFlow] into the volatile field.
     * Idempotent — calling it twice does not start a second collector.
     * Should be invoked from [com.kitobxon.app.KitobxonApp.onCreate].
     */
    fun bootstrap() {
        if (collector != null) return
        collector = scope.launch {
            tokenStore.accessTokenFlow.collect { token = it }
        }
    }

    /**
     * Test-only seam for unit tests that don't run a coroutine bootstrap.
     * Production code should rely on [bootstrap] instead.
     */
    internal fun setForTesting(value: String?) {
        token = value
    }
}
