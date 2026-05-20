package com.kitobxon.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Marker for the process-lifecycle [CoroutineScope]. Used by ViewModels that
 * need to fire-and-forget work (e.g. saving reading/playback progress) which
 * must outlive their own [androidx.lifecycle.ViewModel.onCleared] call.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/**
 * Provides a single SupervisorJob-backed scope on the IO dispatcher that
 * lives for the whole process. This is intentionally NOT cancelled on any
 * lifecycle event — callers should treat it as a best-effort fire-and-forget
 * background channel and pair it with [kotlinx.coroutines.NonCancellable]
 * when invoked from [androidx.lifecycle.ViewModel.onCleared].
 */
@Module
@InstallIn(SingletonComponent::class)
object CoroutineModule {
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
}
