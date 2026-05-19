package com.kitobxon.app.data.repository

import com.kitobxon.app.data.api.*
import com.kitobxon.app.data.local.*
import com.kitobxon.app.domain.model.*
import com.kitobxon.app.util.TokenManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager
) {
    val isLoggedIn: Boolean get() = tokenManager.isLoggedIn

    suspend fun login(email: String, password: String) {
        val resp = api.login(LoginRequest(email, password))
        tokenManager.saveTokens(resp.access_token, resp.refresh_token)
    }

    suspend fun register(email: String, password: String, fullName: String) {
        val resp = api.register(RegisterRequest(email, password, fullName))
        tokenManager.saveTokens(resp.access_token, resp.refresh_token)
    }

    suspend fun logout() = tokenManager.clear()
}

@Singleton
class BookRepository @Inject constructor(
    private val api: BooksApi,
    private val bookDao: BookDao,
    private val categoryDao: CategoryDao
) {
    fun cachedBooks(): Flow<List<Book>> = bookDao.getAll().map { list -> list.map { it.toDomain() } }

    suspend fun fetchBooks(skip: Int = 0, limit: Int = 20, search: String? = null, categoryId: Int? = null): List<Book> {
        val resp = api.getBooks(skip, limit, search, categoryId)
        val entities = resp.items.map { it.toEntity() }
        bookDao.upsertAll(entities)
        return resp.items.map { it.toDomain() }
    }

    suspend fun getBook(id: Int): Book {
        val dto = api.getBook(id)
        bookDao.upsertAll(listOf(dto.toEntity()))
        return dto.toDomain()
    }

    suspend fun getCategories(): List<Category> {
        val list = api.getCategories()
        categoryDao.upsertAll(list.map { CategoryEntity(it.id, it.name, it.description) })
        return list.map { Category(it.id, it.name, it.description) }
    }

    fun cachedCategories(): Flow<List<Category>> = categoryDao.getAll().map { l -> l.map { Category(it.id, it.name, it.description) } }
}

@Singleton
class LibraryRepository @Inject constructor(private val api: LibraryApi) {
    suspend fun getLibrary(status: String? = null): List<LibraryItem> =
        api.getLibrary(status).map { it.toDomain() }

    suspend fun addToLibrary(bookId: Int) = api.addToLibrary(AddToLibraryRequest(bookId))

    suspend fun updateProgress(id: Int, page: Int? = null, audioPos: Int? = null) =
        api.updateProgress(id, UpdateProgressRequest(page, audioPos))

    suspend fun remove(id: Int) = api.removeFromLibrary(id)
}

// Mappers
private fun BookDto.toDomain() = Book(id, title, author, description, cover_url, file_path, file_type, total_pages, category_id, category?.name, tags, created_at)
private fun BookDto.toEntity() = BookEntity(id, title, author, description, cover_url, file_path, file_type, total_pages, category_id, category?.name, tags.joinToString(","), created_at)
private fun BookEntity.toDomain() = Book(id, title, author, description, coverUrl, filePath, fileType, totalPages, categoryId, categoryName, tags.split(",").filter { it.isNotEmpty() }, createdAt)
private fun LibraryItemDto.toDomain() = LibraryItem(id, book_id, book?.toDomain(), status, is_favorite, current_page, audio_position)
