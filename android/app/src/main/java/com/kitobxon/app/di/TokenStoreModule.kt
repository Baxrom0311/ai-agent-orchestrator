package com.kitobxon.app.di

import com.kitobxon.app.data.local.DataStoreTokenStore
import com.kitobxon.app.data.local.TokenStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the [TokenStore] interface to its production [DataStoreTokenStore]
 * implementation. Pulled out of [RepositoryModule] so it can sit alongside
 * the network/storage modules without dragging the repository graph in.
 *
 * Tests can substitute their own binding in a Hilt instrumented test, or
 * (as in [com.kitobxon.app.data.api.TokenAuthenticatorTest]) construct a
 * [TokenStore] fake by hand without touching Hilt at all.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class TokenStoreModule {
    @Binds @Singleton
    abstract fun bindTokenStore(impl: DataStoreTokenStore): TokenStore
}
