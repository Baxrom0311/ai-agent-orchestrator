package com.kitobxon.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.domain.model.LibraryEntry
import com.kitobxon.app.domain.model.ReadingStatus
import com.kitobxon.app.domain.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val entries: List<LibraryEntry> = emptyList(),
    val statusFilter: ReadingStatus? = null,
    val favoritesOnly: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryUiState())
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun setStatusFilter(status: ReadingStatus?) {
        // Selecting a status filter implicitly clears the favorites-only mode
        // because the dedicated favorites endpoint doesn't accept a status arg.
        _state.update { it.copy(statusFilter = status, favoritesOnly = false) }
        refresh()
    }

    fun setFavoritesOnly(only: Boolean) {
        if (_state.value.favoritesOnly == only) return
        _state.update {
            it.copy(
                favoritesOnly = only,
                // Favorites filter is exclusive with status filter — clear it
                // so the user sees a coherent list rather than a stale chip.
                statusFilter = if (only) null else it.statusFilter,
            )
        }
        refresh()
    }

    /**
     * Optimistically flip the favorite flag for [entry], then call the backend.
     * On failure we revert and surface the error.
     */
    fun toggleFavorite(entry: LibraryEntry) {
        val newValue = !entry.isFavorite
        // Optimistic local update first.
        _state.update { current ->
            current.copy(
                entries = current.entries.map { e ->
                    if (e.bookId == entry.bookId) e.copy(isFavorite = newValue) else e
                },
            )
        }
        viewModelScope.launch {
            libraryRepository.setFavorite(entry.bookId, newValue)
                .onSuccess { updated ->
                    _state.update { current ->
                        // If we're in favorites-only mode and the user un-favorited,
                        // drop the entry from the visible list.
                        val filtered = if (current.favoritesOnly && !updated.isFavorite) {
                            current.entries.filterNot { it.bookId == updated.bookId }
                        } else {
                            current.entries.map { e ->
                                if (e.bookId == updated.bookId) {
                                    e.copy(isFavorite = updated.isFavorite)
                                } else {
                                    e
                                }
                            }
                        }
                        current.copy(entries = filtered)
                    }
                }
                .onFailure { err ->
                    // Revert.
                    _state.update { current ->
                        current.copy(
                            entries = current.entries.map { e ->
                                if (e.bookId == entry.bookId) {
                                    e.copy(isFavorite = entry.isFavorite)
                                } else {
                                    e
                                }
                            },
                            error = err.localizedMessage ?: "Amal bajarilmadi",
                        )
                    }
                }
        }
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = if (_state.value.favoritesOnly) {
                libraryRepository.favorites()
            } else {
                libraryRepository.list(status = _state.value.statusFilter)
            }
            result
                .onSuccess { list -> _state.update { it.copy(loading = false, entries = list) } }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = err.localizedMessage ?: "Yuklab bo'lmadi",
                        )
                    }
                }
        }
    }
}
