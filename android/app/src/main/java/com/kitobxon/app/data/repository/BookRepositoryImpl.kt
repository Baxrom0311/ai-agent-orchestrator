package com.kitobxon.app.data.repository

import com.kitobxon.app.data.api.BaseUrlProvider
import com.kitobxon.app.data.api.BookApi
import com.kitobxon.app.data.api.CategoryApi
import com.kitobxon.app.data.local.BookDao
import com.kitobxon.app.data.mapper.toCached
import com.kitobxon.app.data.mapper.toDomain
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.Category
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Books repository with a Room offline cache.
 *
 * Strategy: try the network first. On success, refresh the cache for the
 * matching slice and return fresh data. On failure (e.g. no connectivity),
 * fall back to the cache transparently — but only if the cache has any
 * entries, so a first-launch network failure still surfaces as an error.
 */
@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookApi: BookApi,
    private val bookDao: BookDao,
    private val baseUrlProvider: BaseUrlProvider,
) : BookRepository {

    private val baseUrl: String get() = baseUrlProvider.url

    override suspend fun list(
        skip: Int,
        limit: Int,
        search: String?,
        categoryId: Long?,
    ): Result<List<Book>> {
        val cleanedSearch = search?.takeIf { it.isNotBlank() }
        return runCatching {
            val response = bookApi.list(
                skip = skip,
                limit = limit,
                search = cleanedSearch,
                categoryId = categoryId,
            )
            val now = System.currentTimeMillis()
            bookDao.upsertAll(response.items.map { it.toCached(baseUrl, now) })
            response.items.map { it.toDomain(baseUrl) }
        }.recoverCatching { networkError ->
            val cached = bookDao.list(skip = skip, limit = limit, search = cleanedSearch, categoryId = categoryId)
            if (cached.isEmpty()) throw networkError
            cached.map { it.toDomain(baseUrl) }
        }
    }

    override suspend fun get(id: Long): Result<Book> = runCatching {
        bookApi.get(id).toDomain(baseUrl)
    }.recoverCatching { networkError ->
        bookDao.get(id)?.toDomain(baseUrl) ?: throw networkError
    }
}

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryApi: CategoryApi,
) : CategoryRepository {
    override suspend fun list(): Result<List<Category>> = runCatching {
        categoryApi.list().map { it.toDomain() }
    }
}
