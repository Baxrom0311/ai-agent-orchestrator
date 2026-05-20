package com.kitobxon.app.di

import com.kitobxon.app.data.repository.AudioRepositoryImpl
import com.kitobxon.app.data.repository.AuthRepositoryImpl
import com.kitobxon.app.data.repository.BookRepositoryImpl
import com.kitobxon.app.data.repository.CategoryRepositoryImpl
import com.kitobxon.app.data.repository.LibraryRepositoryImpl
import com.kitobxon.app.domain.repository.AudioRepository
import com.kitobxon.app.domain.repository.AuthRepository
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.CategoryRepository
import com.kitobxon.app.domain.repository.LibraryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindAuthRepo(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindBookRepo(impl: BookRepositoryImpl): BookRepository

    @Binds @Singleton
    abstract fun bindCategoryRepo(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindLibraryRepo(impl: LibraryRepositoryImpl): LibraryRepository

    @Binds @Singleton
    abstract fun bindAudioRepo(impl: AudioRepositoryImpl): AudioRepository
}
