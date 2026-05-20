package com.kitobxon.app.data.mapper

import com.kitobxon.app.data.api.dto.AudioDto
import com.kitobxon.app.data.api.dto.BookDto
import com.kitobxon.app.data.api.dto.CategoryDto
import com.kitobxon.app.data.api.dto.LibraryEntryDto
import com.kitobxon.app.data.api.dto.UserDto
import com.kitobxon.app.domain.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for the DTO → domain mappers. These are pure functions so we can
 * exercise them on a plain JVM without Robolectric.
 *
 * The most important behavior we want to pin is the URL resolver in
 * [resolveAbsoluteUrl] (called from [BookDto.toDomain] and [BookDto.toCached])
 * because Coil and ExoPlayer can only fetch absolute URLs, but the backend
 * returns relative `/api/...` paths. Getting this wrong silently breaks every
 * cover and audio request in the app.
 */
class MappersTest {

    private val baseUrl = "http://10.0.2.2:8000/api/"

    private fun bookDto(coverUrl: String?, filePath: String? = null): BookDto = BookDto(
        id = 1,
        title = "Title",
        author = "Author",
        description = null,
        coverPath = null,
        coverUrl = coverUrl,
        filePath = filePath,
        fileType = if (filePath != null) "pdf" else null,
        totalPages = null,
        categoryId = null,
        category = null,
        tags = emptyList(),
        createdAt = "2024-01-01T00:00:00Z",
        updatedAt = "2024-01-01T00:00:00Z",
    )

    @Test
    fun `BookDto toDomain resolves a relative cover path to an absolute URL`() {
        val domain = bookDto(coverUrl = "/api/books/1/cover").toDomain(baseUrl)
        // Host is the scheme+host portion of baseUrl, with a single slash before the path.
        assertEquals("http://10.0.2.2:8000/api/books/1/cover", domain.coverUrl)
    }

    @Test
    fun `BookDto toDomain leaves an already-absolute URL alone`() {
        val absolute = "https://cdn.example.com/covers/1.jpg"
        val domain = bookDto(coverUrl = absolute).toDomain(baseUrl)
        assertEquals(absolute, domain.coverUrl)
    }

    @Test
    fun `BookDto toDomain returns null cover when the input is null or blank`() {
        assertNull(bookDto(coverUrl = null).toDomain(baseUrl).coverUrl)
        assertNull(bookDto(coverUrl = "  ").toDomain(baseUrl).coverUrl)
    }

    @Test
    fun `BookDto toDomain handles a non-leading-slash relative cover path`() {
        // Server might return "uploads/covers/1.jpg" without a leading slash;
        // the resolver should still produce a valid absolute URL.
        val domain = bookDto(coverUrl = "uploads/covers/1.jpg").toDomain(baseUrl)
        assertEquals("http://10.0.2.2:8000/uploads/covers/1.jpg", domain.coverUrl)
    }

    @Test
    fun `BookDto toCached mirrors the resolved URL so offline renders match online`() {
        val cached = bookDto(coverUrl = "/api/books/1/cover").toCached(baseUrl, now = 1_700_000_000L)
        assertEquals("http://10.0.2.2:8000/api/books/1/cover", cached.coverUrl)
        assertEquals(1_700_000_000L, cached.cachedAt)
    }

    @Test
    fun `LibraryEntryDto toDomain maps wire status and book payload`() {
        val entry = LibraryEntryDto(
            id = 9,
            userId = 1,
            bookId = 1,
            status = "reading",
            isFavorite = true,
            currentPage = 12,
            lastReadAt = null,
            createdAt = "2024-01-01T00:00:00Z",
            book = bookDto(coverUrl = "/api/books/1/cover"),
        ).toDomain(baseUrl)

        assertEquals(9L, entry.id)
        assertEquals(ReadingStatus.Reading, entry.status)
        assertTrue(entry.isFavorite)
        assertEquals(12, entry.currentPage)
        assertNotNull(entry.book)
        assertEquals("http://10.0.2.2:8000/api/books/1/cover", entry.book?.coverUrl)
    }

    @Test
    fun `UserDto toDomain trims to the four fields the UI actually reads`() {
        val user = UserDto(
            id = 1,
            email = "a@b.com",
            fullName = "Adam B.",
            isAdmin = true,
            createdAt = "2024-01-01T00:00:00Z",
            updatedAt = "2024-01-02T00:00:00Z",
        ).toDomain()
        assertEquals(1L, user.id)
        assertEquals("a@b.com", user.email)
        assertEquals("Adam B.", user.fullName)
        assertTrue(user.isAdmin)
    }

    @Test
    fun `CategoryDto toDomain copies id, name, description`() {
        val cat = CategoryDto(
            id = 7,
            name = "Roman",
            description = "Bayonli",
            createdAt = "2024-01-01T00:00:00Z",
        ).toDomain()
        assertEquals(7L, cat.id)
        assertEquals("Roman", cat.name)
        assertEquals("Bayonli", cat.description)
    }

    @Test
    fun `AudioDto toDomain attaches the supplied stream URL verbatim`() {
        val streamUrl = "http://10.0.2.2:8000/api/books/1/audio/stream"
        val audio = AudioDto(
            id = 1,
            bookId = 1,
            filePath = "audio/1.mp3",
            durationSeconds = 1234.5,
            format = "mp3",
            bitrate = 128,
            fileSize = 12_345L,
            createdAt = "2024-01-01T00:00:00Z",
        ).toDomain(streamUrl)
        assertEquals(streamUrl, audio.streamUrl)
        assertEquals(1234.5, audio.durationSeconds, 0.0001)
        assertEquals("mp3", audio.format)
    }
}
