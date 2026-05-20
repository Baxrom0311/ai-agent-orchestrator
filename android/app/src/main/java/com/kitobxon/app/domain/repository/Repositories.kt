package com.kitobxon.app.domain.repository

import com.kitobxon.app.domain.model.AudioMetadata
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.Category
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isAuthenticated: Flow<Boolean>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String, fullName: String): Result<User>
    suspend fun me(): Result<User>
    suspend fun logout()
}

interface BookRepository {
    suspend fun list(skip: Int = 0, limit: Int = 20, search: String? = null, categoryId: Long? = null): Result<List<Book>>
    suspend fun get(id: Long): Result<Book>
}

interface CategoryRepository {
    suspend fun list(): Result<List<Category>>
}

interface LibraryRepository {
    suspend fun list(status: ReadingStatus? = null, skip: Int = 0, limit: Int = 20): Result<List<LibraryEntry>>
    suspend fun favorites(): Result<List<LibraryEntry>>
    suspend fun add(bookId: Long): Result<LibraryEntry>
    suspend fun remove(bookId: Long): Result<Unit>
    suspend fun setFavorite(bookId: Long, favorite: Boolean): Result<LibraryEntry>
    suspend fun setStatus(bookId: Long, status: ReadingStatus): Result<LibraryEntry>
    suspend fun setProgress(bookId: Long, currentPage: Int): Result<LibraryEntry>
}

interface AudioRepository {
    suspend fun metadata(bookId: Long): Result<AudioMetadata>
    suspend fun loadProgress(bookId: Long): Result<Double>
    suspend fun saveProgress(bookId: Long, positionSeconds: Double): Result<Unit>
    fun streamUrl(bookId: Long): String
}
