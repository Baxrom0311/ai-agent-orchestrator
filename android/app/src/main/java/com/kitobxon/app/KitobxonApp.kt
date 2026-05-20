package com.kitobxon.app

import android.app.Application
import com.kitobxon.app.data.api.TokenCache
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application entry — bootstraps Hilt's dependency graph and starts the
 * non-blocking [TokenCache] mirror of the persisted access token so that
 * [com.kitobxon.app.data.api.AuthInterceptor] can read the latest value
 * without ever calling [kotlinx.coroutines.runBlocking].
 */
@HiltAndroidApp
class KitobxonApp : Application() {

    @Inject lateinit var tokenCache: TokenCache

    override fun onCreate() {
        super.onCreate()
        tokenCache.bootstrap()
    }
}
