package com.kitobxon.app.ui.book

import androidx.lifecycle.SavedStateHandle
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.LibraryRepository
import com.kitobxon.app.ui.navigation.Route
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [BookDetailViewModel.resolveLibraryStatus]'s in-library /
 * is-favorite detection. Exercised through the public init/load() entrypoint.
 *
 * Three primary cases:
 *   1. Book not in library at all → inLibrary=false, isFavorite=false.
 *   2. Book is favorited → resolved via the cheap /favorites endpoint with
 *      no list pagination needed.
 *   3. Book is in the library but not favorited and lives past the first
 *      page → resolved by paging through /library until found.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModelTest {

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
    fun `book not in library yields inLibrary=false and isFavorite=false`() = runTest(dispatcher) {
        val bookId = 42L
        val library = FakeLibraryRepository(
            favorites = emptyList(),
            pages = listOf(emptyList()),
        )
        val vm = buildViewModel(bookId, library = library)
        advanceUntilIdle()

        assertFalse(vm.state.value.inLibrary)
        assertFalse(vm.state.value.isFavorite)
        assertEquals(1, library.favoritesCalls)
        // One page request returning < PAGE_SIZE entries is enough to stop scanning.
        assertEquals(1, library.listCalls.size)
    }

    @Test
    fun `book found via favorites short-circuits the list scan`() = runTest(dispatcher) {
        val bookId = 7L
        val library = FakeLibraryRepository(
            favorites = listOf(entry(bookId, isFavorite = true)),
            pages = listOf(emptyList()), // would also satisfy not-found, but should not run
        )
        val vm = buildViewModel(bookId, library = library)
        advanceUntilIdle()

        assertTrue(vm.state.value.inLibrary)
        assertTrue(vm.state.value.isFavorite)
        assertEquals(1, library.favoritesCalls)
        assertEquals(0, library.listCalls.size)
    }

    @Test
    fun `book found on the second page sets inLibrary without isFavorite`() = runTest(dispatcher) {
        val bookId = 250L
        val firstPage = (0 until 100).map { entry(it.toLong()) }
        val secondPage = listOf(entry(bookId, isFavorite = false)) + (101 until 150).map { entry(it.toLong()) }
        val library = FakeLibraryRepository(
            favorites = emptyList(),
            pages = listOf(firstPage, secondPage),
        )
        val vm = buildViewModel(bookId, library = library)
        advanceUntilIdle()

        assertTrue("book found on page 2 should mark inLibrary", vm.state.value.inLibrary)
        assertFalse(vm.state.value.isFavorite)
        assertEquals(1, library.favoritesCalls)
        // Two list calls: skip=0,limit=100 then skip=100,limit=100.
        assertEquals(2, library.listCalls.size)
        assertEquals(0 to 100, library.listCalls[0])
        assertEquals(100 to 100, library.listCalls[1])
    }

    @Test
    fun `loaded book is reflected in state`() = runTest(dispatcher) {
        val bookId = 1L
        val vm = buildViewModel(bookId)
        advanceUntilIdle()

        assertNotNull("book should be loaded", vm.state.value.book)
        assertEquals(bookId, vm.state.value.book?.id)
        assertFalse(vm.state.value.loading)
    }

    private fun buildViewModel(
        bookId: Long,
        library: FakeLibraryRepository = FakeLibraryRepository(emptyList(), listOf(emptyList())),
    ): BookDetailViewModel {
        val handle = SavedStateHandle(mapOf(Route.BookDetail.ARG_BOOK_ID to bookId))
        return BookDetailViewModel(
            bookRepository = FakeBookRepository(),
            libraryRepository = library,
            savedStateHandle = handle,
        )
    }

    private fun entry(
        bookId: Long,
        status: ReadingStatus = ReadingStatus.Reading,
        isFavorite: Boolean = false,
    ): LibraryEntry = LibraryEntry(
        id = bookId * 10,
        bookId = bookId,
        status = status,
        isFavorite = isFavorite,
        currentPage = 0,
        book = makeBook(bookId),
    )

    private fun makeBook(id: Long) = Book(
        id = id,
        title = "Book $id",
        author = "Author $id",
        description = null,
        coverUrl = null,
        filePath = null,
        fileType = null,
        totalPages = 100,
        category = null,
        tags = emptyList(),
        hasAudio = false,
    )

    private inner class FakeBookRepository : BookRepository {
        override suspend fun list(skip: Int, limit: Int, search: String?, categoryId: Long?): Result<List<Book>> =
            Result.success(emptyList())

        override suspend fun get(id: Long): Result<Book> = Result.success(makeBook(id))
    }

    /**
     * Pages-based fake. `pages[N]` is returned for the request with
     * `skip = N * PAGE_SIZE`. Out-of-range skips return an empty list.
     */
    private inner class FakeLibraryRepository(
        private val favorites: List<LibraryEntry>,
        private val pages: List<List<LibraryEntry>>,
    ) : LibraryRepository {
        var favoritesCalls: Int = 0
            private set
        val listCalls: MutableList<Pair<Int, Int>> = mutableListOf()

        override suspend fun list(
            status: ReadingStatus?,
            skip: Int,
            limit: Int,
        ): Result<List<LibraryEntry>> {
            listCalls += skip to limit
            val pageIndex = if (limit == 0) 0 else skip / limit
            val page = pages.getOrNull(pageIndex) ?: emptyList()
            return Result.success(page)
        }

        override suspend fun favorites(): Result<List<LibraryEntry>> {
            favoritesCalls += 1
            return Result.success(favorites)
        }

        override suspend fun add(bookId: Long): Result<LibraryEntry> =
            Result.failure(NotImplementedError())

        override suspend fun remove(bookId: Long): Result<Unit> =
            Result.failure(NotImplementedError())

        override suspend fun setFavorite(bookId: Long, favorite: Boolean): Result<LibraryEntry> =
            Result.failure(NotImplementedError())

        override suspend fun setStatus(bookId: Long, status: ReadingStatus): Result<LibraryEntry> =
            Result.failure(NotImplementedError())

        override suspend fun setProgress(bookId: Long, currentPage: Int): Result<LibraryEntry> =
            Result.failure(NotImplementedError())
    }
}
