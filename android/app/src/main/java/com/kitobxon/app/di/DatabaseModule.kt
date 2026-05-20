package com.kitobxon.app.di

import android.content.Context
import androidx.room.Room
import com.kitobxon.app.data.local.AppDatabase
import com.kitobxon.app.data.local.BookDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing the Room offline cache. Kept separate from the rest
 * of the data layer so adding more entities later is a single-file change.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "kitobxon.db")
            // No persistent migrations defined yet — the cache is non-critical
            // user data, so a destructive fallback is acceptable for now.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideBookDao(database: AppDatabase): BookDao = database.bookDao()
}
