package com.kitobxon.app.data.repository

import com.kitobxon.app.data.api.BaseUrlProvider
import com.kitobxon.app.data.api.LibraryApi
import com.kitobxon.app.data.api.dto.LibraryStatusUpdateDto
import com.kitobxon.app.data.api.dto.ReadingProgressUpdateDto
import com.kitobxon.app.data.mapper.toDomain
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.repository.LibraryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepositoryImpl @Inject constructor(
    private val libraryApi: LibraryApi,
    private val baseUrlProvider: BaseUrlProvider,
) : LibraryRepository {

    private val baseUrl: String get() = baseUrlProvider.url

    override suspend fun list(status: ReadingStatus?, skip: Int, limit: Int): Result<List<LibraryEntry>> =
        runCatching {
            libraryApi.list(status = status?.wire, skip = skip, limit = limit)
                .items
                .map { it.toDomain(baseUrl) }
        }

    override suspend fun favorites(): Result<List<LibraryEntry>> = runCatching {
        libraryApi.favorites().map { it.toDomain(baseUrl) }
    }

    override suspend fun add(bookId: Long): Result<LibraryEntry> = runCatching {
        libraryApi.add(bookId).toDomain(baseUrl)
    }

    override suspend fun remove(bookId: Long): Result<Unit> = runCatching {
        libraryApi.remove(bookId)
    }

    override suspend fun setFavorite(bookId: Long, favorite: Boolean): Result<LibraryEntry> =
        runCatching {
            libraryApi.updateStatus(bookId, LibraryStatusUpdateDto(isFavorite = favorite))
                .toDomain(baseUrl)
        }

    override suspend fun setStatus(bookId: Long, status: ReadingStatus): Result<LibraryEntry> =
        runCatching {
            libraryApi.updateStatus(bookId, LibraryStatusUpdateDto(status = status.wire))
                .toDomain(baseUrl)
        }

    override suspend fun setProgress(bookId: Long, currentPage: Int): Result<LibraryEntry> =
        runCatching {
            libraryApi.updateProgress(bookId, ReadingProgressUpdateDto(currentPage))
                .toDomain(baseUrl)
        }
}
