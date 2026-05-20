package com.kitobxon.app.ui.library

import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.repository.LibraryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [LibraryViewModel]'s filter and favorite-toggle logic.
 *
 * We use a fake [LibraryRepository] so the test stays a pure JVM unit test —
 * no Robolectric, no MockK, no instrumentation. The fake records the
 * requested filter so we can assert the call sites correctly map UI intent
 * onto repository calls.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `setStatusFilter clears favoritesOnly and queries with the new status`() = runTest(dispatcher) {
        val repo = FakeLibraryRepository(
            byStatus = mapOf(
                null to listOf(entry(1, status = ReadingStatus.Reading)),
                ReadingStatus.Completed to listOf(entry(2, status = ReadingStatus.Completed)),
            ),
        )
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()

        vm.setFavoritesOnly(true)
        advanceUntilIdle()
        assertTrue(vm.state.value.favoritesOnly)

        vm.setStatusFilter(ReadingStatus.Completed)
        advanceUntilIdle()

        // Status filter should re-engage and favorites-only should clear.
        assertEquals(ReadingStatus.Completed, vm.state.value.statusFilter)
        assertFalse(vm.state.value.favoritesOnly)
        assertEquals(listOf(2L), vm.state.value.entries.map { it.bookId })
    }

    @Test
    fun `setFavoritesOnly switches to the favorites endpoint`() = runTest(dispatcher) {
        val repo = FakeLibraryRepository(
            byStatus = mapOf(null to listOf(entry(1), entry(2, isFavorite = true))),
            favorites = listOf(entry(2, isFavorite = true)),
        )
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        assertEquals(2, vm.state.value.entries.size)

        vm.setFavoritesOnly(true)
        advanceUntilIdle()

        assertTrue(vm.state.value.favoritesOnly)
        assertEquals(1, repo.favoritesCalls)
        assertEquals(listOf(2L), vm.state.value.entries.map { it.bookId })
    }

    @Test
    fun `setFavoritesOnly with same value is a no-op`() = runTest(dispatcher) {
        val repo = FakeLibraryRepository(byStatus = mapOf(null to emptyList()))
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        val initialListCalls = repo.listCalls

        vm.setFavoritesOnly(false)
        advanceUntilIdle()

        // No additional refresh should occur.
        assertEquals(initialListCalls, repo.listCalls)
    }

    @Test
    fun `toggleFavorite flips the entry, calls setFavorite, and persists on success`() =
        runTest(dispatcher) {
            val initial = entry(1, isFavorite = false)
            val repo = FakeLibraryRepository(byStatus = mapOf(null to listOf(initial)))
            val vm = LibraryViewModel(repo)
            advanceUntilIdle()

            vm.toggleFavorite(initial)
            // Optimistic update is synchronous from the caller's viewpoint.
            assertTrue(vm.state.value.entries.first().isFavorite)
            advanceUntilIdle()

            assertEquals(listOf(1L to true), repo.setFavoriteCalls)
            assertTrue(vm.state.value.entries.first().isFavorite)
        }

    @Test
    fun `toggleFavorite reverts on failure and surfaces the error message`() =
        runTest(dispatcher) {
            val initial = entry(1, isFavorite = true)
            val repo = FakeLibraryRepository(
                byStatus = mapOf(null to listOf(initial)),
                setFavoriteResult = Result.failure(IllegalStateException("nope")),
            )
            val vm = LibraryViewModel(repo)
            advanceUntilIdle()

            vm.toggleFavorite(initial)
            advanceUntilIdle()

            assertTrue(
                "favorite flag should revert to original on failure",
                vm.state.value.entries.first().isFavorite,
            )
            assertEquals("nope", vm.state.value.error)
        }

    @Test
    fun `toggleFavorite removes the entry from a favorites-only list when un-favorited`() =
        runTest(dispatcher) {
            val a = entry(1, isFavorite = true)
            val b = entry(2, isFavorite = true)
            val repo = FakeLibraryRepository(
                byStatus = mapOf(null to listOf(a, b)),
                favorites = listOf(a, b),
            )
            val vm = LibraryViewModel(repo)
            advanceUntilIdle()

            vm.setFavoritesOnly(true)
            advanceUntilIdle()
            assertEquals(2, vm.state.value.entries.size)

            vm.toggleFavorite(a)
            advanceUntilIdle()

            // After un-favoriting in favorites-only mode, the entry should be gone.
            assertEquals(listOf(2L), vm.state.value.entries.map { it.bookId })
        }

    private fun entry(
        bookId: Long,
        status: ReadingStatus = ReadingStatus.Reading,
        isFavorite: Boolean = false,
        currentPage: Int = 0,
    ): LibraryEntry = LibraryEntry(
        id = bookId * 10,
        bookId = bookId,
        status = status,
        isFavorite = isFavorite,
        currentPage = currentPage,
        book = Book(
            id = bookId,
            title = "Book $bookId",
            author = "Author",
            description = null,
            coverUrl = null,
            filePath = null,
            fileType = null,
            totalPages = 100,
            category = null,
            tags = emptyList(),
            hasAudio = false,
        ),
    )

    /**
     * Hand-rolled fake — keeps the test free of mocking libraries while still
     * letting us verify which methods the ViewModel called.
     */
    private class FakeLibraryRepository(
        private val byStatus: Map<ReadingStatus?, List<LibraryEntry>> = emptyMap(),
        private val favorites: List<LibraryEntry> = emptyList(),
        private val setFavoriteResult: Result<LibraryEntry>? = null,
    ) : LibraryRepository {
        var listCalls: Int = 0
            private set
        var favoritesCalls: Int = 0
            private set
        val setFavoriteCalls: MutableList<Pair<Long, Boolean>> = mutableListOf()

        override suspend fun list(
            status: ReadingStatus?,
            skip: Int,
            limit: Int,
        ): Result<List<LibraryEntry>> {
            listCalls += 1
            return Result.success(byStatus[status].orEmpty())
        }

        override suspend fun favorites(): Result<List<LibraryEntry>> {
            favoritesCalls += 1
            return Result.success(favorites)
        }

        override suspend fun add(bookId: Long): Result<LibraryEntry> =
            Result.failure(NotImplementedError())

        override suspend fun remove(bookId: Long): Result<Unit> =
            Result.failure(NotImplementedError())

        override suspend fun setFavorite(bookId: Long, favorite: Boolean): Result<LibraryEntry> {
            setFavoriteCalls += bookId to favorite
            // Default success: synthesize an entry that reflects the new flag.
            val matching = byStatus.values.flatten().firstOrNull { it.bookId == bookId }
                ?: favorites.firstOrNull { it.bookId == bookId }
            val updated = matching?.copy(isFavorite = favorite)
            return setFavoriteResult ?: updated?.let { Result.success(it) }
                ?: Result.failure(IllegalStateException("No such entry"))
        }

        override suspend fun setStatus(bookId: Long, status: ReadingStatus): Result<LibraryEntry> =
            Result.failure(NotImplementedError())

        override suspend fun setProgress(bookId: Long, currentPage: Int): Result<LibraryEntry> =
            Result.failure(NotImplementedError())
    }
}
