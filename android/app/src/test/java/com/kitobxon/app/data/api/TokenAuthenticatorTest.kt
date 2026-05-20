package com.kitobxon.app.data.api

import com.google.gson.Gson
import com.kitobxon.app.data.local.TokenStore
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Tests for [TokenAuthenticator] using a [MockWebServer] in front of a real
 * [OkHttpClient]. Robolectric not required — the authenticator only uses
 * OkHttp + Kotlin APIs and we substitute a fake [TokenStore] for the
 * Android-specific DataStore-backed implementation.
 *
 * What we pin here is the contract that lets the rest of the app trust the
 * "Bearer" header:
 *
 *  1. A 401 triggers exactly one /auth/refresh call.
 *  2. The new access token is written to the token store and the request
 *     is replayed with the new header.
 *  3. If refresh itself returns 401 the store is wiped (so the UI can react
 *     and bounce the user to login).
 *  4. The /auth/refresh request itself does NOT carry a stale Authorization
 *     header (would otherwise re-trigger the authenticator recursively).
 */
class TokenAuthenticatorTest {

    private lateinit var server: MockWebServer
    private lateinit var tokenStore: FakeTokenStore
    private lateinit var clientUnderTest: OkHttpClient
    private lateinit var bootstrapScope: CoroutineScope

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val baseUrl = server.url("/").toString()
        tokenStore = FakeTokenStore(access = "stale-access", refresh = "valid-refresh")
        val gson = Gson()
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .build()
        val authenticator = TokenAuthenticator(
            tokenStore = tokenStore,
            gson = gson,
            refreshClient = refreshClient,
            baseUrlProvider = BaseUrlProvider(baseUrl),
        )

        // Build the OkHttpClient under test — it needs both the auth
        // interceptor (so the initial request carries a Bearer header) AND
        // the authenticator (so 401 triggers a refresh). The interceptor now
        // reads from a [TokenCache] rather than blocking on the store, so we
        // wire one up and seed it with the initial value the test expects.
        bootstrapScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val tokenCache = TokenCache(tokenStore, bootstrapScope)
        tokenCache.setForTesting("stale-access")
        val authInterceptor = AuthInterceptor(tokenCache)
        clientUnderTest = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .authenticator(authenticator)
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
        bootstrapScope.cancel()
    }

    @Test
    fun `401 triggers refresh and replays the original request with the new token`() {
        // 1) original protected call → 401
        server.enqueue(MockResponse().setResponseCode(401))
        // 2) /auth/refresh → 200 with new token pair
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"access_token":"new-access","refresh_token":"new-refresh","token_type":"bearer"}""")
        )
        // 3) replayed protected call → 200
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))

        val request = Request.Builder().url(server.url("/protected")).get().build()
        val response = clientUnderTest.newCall(request).execute()

        assertEquals(200, response.code)
        assertEquals("ok", response.body?.string())
        assertEquals("new-access", tokenStore.snapshotAccess)
        assertEquals("new-refresh", tokenStore.snapshotRefresh)

        // First request: the AuthInterceptor attached the stale token.
        val first = server.takeRequest()
        assertEquals("/protected", first.path)
        assertEquals("Bearer stale-access", first.getHeader("Authorization"))

        // Second request: the refresh, with X-Skip-Auth header so the
        // interceptor doesn't re-add the stale token.
        val refresh = server.takeRequest()
        assertEquals("/auth/refresh", refresh.path)
        assertEquals("POST", refresh.method)
        assertNull(refresh.getHeader("Authorization"))

        // Third request: replayed with the new token.
        val replay = server.takeRequest()
        assertEquals("/protected", replay.path)
        assertEquals("Bearer new-access", replay.getHeader("Authorization"))
    }

    @Test
    fun `refresh failure clears the token store and surfaces the original 401`() {
        server.enqueue(MockResponse().setResponseCode(401))
        // Refresh fails — the authenticator should NOT keep retrying.
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"detail":"invalid refresh"}"""))

        val request = Request.Builder().url(server.url("/protected")).get().build()
        val response = clientUnderTest.newCall(request).execute()

        // The original 401 propagates back to the caller.
        assertEquals(401, response.code)
        // Tokens were wiped so the UI can react.
        assertNull(tokenStore.snapshotAccess)
        assertNull(tokenStore.snapshotRefresh)
    }

    /**
     * In-memory stand-in for the real Hilt-injected DataStore-backed
     * [TokenStore]. We model the interface surface area exactly — the
     * authenticator and interceptor only call into [TokenStore], not the
     * concrete implementation, so this is the smallest valid double.
     */
    private class FakeTokenStore(access: String?, refresh: String?) : TokenStore {
        private val accessFlow = MutableStateFlow(access)
        private val refreshFlow = MutableStateFlow(refresh)

        val snapshotAccess: String? get() = accessFlow.value
        val snapshotRefresh: String? get() = refreshFlow.value

        override val accessTokenFlow: Flow<String?> get() = accessFlow.asStateFlow()
        override val refreshTokenFlow: Flow<String?> get() = refreshFlow.asStateFlow()

        override suspend fun accessToken(): String? = accessFlow.value
        override suspend fun refreshToken(): String? = refreshFlow.value
        override suspend fun save(access: String, refresh: String?) {
            accessFlow.value = access
            if (refresh != null) refreshFlow.value = refresh
        }
        override suspend fun saveAccess(access: String) {
            accessFlow.value = access
        }
        override suspend fun clear() {
            accessFlow.value = null
            refreshFlow.value = null
        }
        override suspend fun hasAccessToken(): Boolean = !accessFlow.value.isNullOrBlank()
    }
}
