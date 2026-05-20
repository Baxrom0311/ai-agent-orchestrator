package com.kitobxon.app.ui.book

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.LibraryRepository
import com.kitobxon.app.ui.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookDetailUiState(
    val book: Book? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val inLibrary: Boolean = false,
    val isFavorite: Boolean = false,
    val mutating: Boolean = false,
)

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val libraryRepository: LibraryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val bookId: Long =
        savedStateHandle.get<Long>(Route.BookDetail.ARG_BOOK_ID)
            ?: error("Missing bookId")

    val id: Long get() = bookId

    private val _state = MutableStateFlow(BookDetailUiState())
    val state: StateFlow<BookDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            bookRepository.get(bookId)
                .onSuccess { book -> _state.update { it.copy(loading = false, book = book) } }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = err.localizedMessage ?: "Yuklashda xatolik",
                        )
                    }
                }
            resolveLibraryStatus()
        }
    }

    /**
     * Determines whether the current book is in the user's library and whether
     * it is favorited. The backend has no per-entry GET, so we approximate by:
     *
     *  1. Calling [LibraryRepository.favorites] — cheap, returns the
     *     user's full favorites list. A hit here implies inLibrary + favorite.
     *  2. Otherwise paging through [LibraryRepository.list] in
     *     [PAGE_SIZE]-sized chunks until either the entry is found, the
     *     server returns a partial page, or [MAX_SCAN_ITEMS] entries have
     *     been scanned. The cap protects pathologically large libraries from
     *     blocking the detail screen on slow connections.
     *
     * Errors from either call are swallowed: the detail page should still be
     * usable for unauthenticated previews, offline scenarios, or when the
     * library endpoint is temporarily unavailable.
     */
    private suspend fun resolveLibraryStatus() {
        val favoriteHit = libraryRepository.favorites().getOrNull()
            ?.firstOrNull { it.bookId == bookId }
        if (favoriteHit != null) {
            // The /favorites endpoint contract: every entry it returns is
            // favorited, so we can mark inLibrary=true regardless. The
            // entry's own flag is preferred for forward-compat.
            _state.update {
                it.copy(inLibrary = true, isFavorite = favoriteHit.isFavorite)
            }
            return
        }

        val listHit = scanLibraryPages()
        _state.update {
            it.copy(
                inLibrary = listHit != null,
                isFavorite = listHit?.isFavorite ?: false,
            )
        }
    }

    private suspend fun scanLibraryPages(): LibraryEntry? {
        var skip = 0
        while (skip < MAX_SCAN_ITEMS) {
            val page = libraryRepository.list(status = null, skip = skip, limit = PAGE_SIZE)
                .getOrNull() ?: return null
            page.firstOrNull { it.bookId == bookId }?.let { return it }
            if (page.size < PAGE_SIZE) return null
            skip += PAGE_SIZE
        }
        return null
    }

    fun toggleLibrary() {
        if (_state.value.mutating) return
        _state.update { it.copy(mutating = true) }
        viewModelScope.launch {
            val res = if (_state.value.inLibrary) {
                libraryRepository.remove(bookId).map { false }
            } else {
                libraryRepository.add(bookId).map { true }
            }
            res
                .onSuccess { added ->
                    _state.update {
                        it.copy(
                            mutating = false,
                            inLibrary = added,
                            // Removing from library implicitly clears favorite.
                            isFavorite = if (added) it.isFavorite else false,
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            mutating = false,
                            error = err.localizedMessage ?: "Amal bajarilmadi",
                        )
                    }
                }
        }
    }

    /**
     * Flip the favorite flag for this book. No-op if the book isn't in the
     * library yet (the UI gates this) or another mutation is in flight.
     * Optimistic updates would be nice but a single round-trip is fine for
     * a one-tap action.
     */
    fun toggleFavorite() {
        val current = _state.value
        if (current.mutating || !current.inLibrary) return
        val next = !current.isFavorite
        _state.update { it.copy(mutating = true) }
        viewModelScope.launch {
            libraryRepository.setFavorite(bookId, next)
                .onSuccess { entry ->
                    _state.update { it.copy(mutating = false, isFavorite = entry.isFavorite) }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            mutating = false,
                            error = err.localizedMessage ?: "Amal bajarilmadi",
                        )
                    }
                }
        }
    }

    private companion object {
        /** Library list page size. Backend default is 20; 100 is the documented max. */
        const val PAGE_SIZE = 100

        /** Hard cap so a huge library doesn't block the detail screen. */
        const val MAX_SCAN_ITEMS = 1000
    }
}
