package com.kitobxon.app.data.mapper

import com.kitobxon.app.data.api.dto.AudioDto
import com.kitobxon.app.data.api.dto.BookDto
import com.kitobxon.app.data.api.dto.CategoryDto
import com.kitobxon.app.data.api.dto.LibraryEntryDto
import com.kitobxon.app.data.api.dto.UserDto
import com.kitobxon.app.data.local.CachedBook
import com.kitobxon.app.domain.model.AudioMetadata
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.Category
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.model.User

/**
 * Resolves a possibly-relative URL returned by the backend (e.g.
 * `/api/books/12/cover`) into an absolute URL that Coil/OkHttp can fetch.
 *
 * - null/blank → null
 * - already absolute (`http://`/`https://`) → returned unchanged
 * - otherwise concatenated with the scheme+host portion of [baseUrl] with
 *   exactly one slash between them.
 */
private fun resolveAbsoluteUrl(raw: String?, baseUrl: String): String? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    // Extract scheme + host (+ port) from baseUrl, dropping any path.
    val host = run {
        val schemeIdx = baseUrl.indexOf("://")
        if (schemeIdx < 0) return@run baseUrl.trimEnd('/')
        val afterScheme = schemeIdx + 3
        val pathIdx = baseUrl.indexOf('/', startIndex = afterScheme)
        if (pathIdx < 0) baseUrl else baseUrl.substring(0, pathIdx)
    }.trimEnd('/')
    val path = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
    return host + path
}

fun UserDto.toDomain() = User(
    id = id,
    email = email,
    fullName = fullName,
    isAdmin = isAdmin,
)

fun CategoryDto.toDomain() = Category(
    id = id,
    name = name,
    description = description,
)

fun BookDto.toDomain(baseUrl: String, hasAudio: Boolean = false) = Book(
    id = id,
    title = title,
    author = author,
    description = description,
    coverUrl = resolveAbsoluteUrl(coverUrl, baseUrl),
    filePath = filePath,
    fileType = fileType,
    totalPages = totalPages,
    category = category?.toDomain(),
    tags = tags,
    hasAudio = hasAudio,
)

fun LibraryEntryDto.toDomain(baseUrl: String) = LibraryEntry(
    id = id,
    bookId = bookId,
    status = ReadingStatus.fromWire(status),
    isFavorite = isFavorite,
    currentPage = currentPage,
    book = book?.toDomain(baseUrl),
)

fun AudioDto.toDomain(streamUrl: String) = AudioMetadata(
    id = id,
    bookId = bookId,
    durationSeconds = durationSeconds,
    format = format,
    bitrate = bitrate,
    fileSize = fileSize,
    streamUrl = streamUrl,
)

fun BookDto.toCached(baseUrl: String, now: Long = System.currentTimeMillis()) = CachedBook(
    id = id,
    title = title,
    author = author,
    description = description,
    // Persist the resolved absolute URL so cached entries also work after a
    // base-URL change is rare; if baseUrl changes between launches we'll
    // re-resolve on read via CachedBook.toDomain anyway.
    coverUrl = resolveAbsoluteUrl(coverUrl, baseUrl),
    filePath = filePath,
    fileType = fileType,
    totalPages = totalPages,
    categoryId = categoryId ?: category?.id,
    categoryName = category?.name,
    tags = tags,
    cachedAt = now,
)

fun CachedBook.toDomain(baseUrl: String): Book = Book(
    id = id,
    title = title,
    author = author,
    description = description,
    coverUrl = resolveAbsoluteUrl(coverUrl, baseUrl),
    filePath = filePath,
    fileType = fileType,
    totalPages = totalPages,
    category = categoryId?.let { cid ->
        Category(id = cid, name = categoryName ?: "", description = null)
    },
    tags = tags,
    hasAudio = false,
)
