package com.kitobxon.app.ui.book

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.repository.BookRepository
import com.kitobxon.app.data.repository.LibraryRepository
import com.kitobxon.app.domain.model.Book
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val bookRepo: BookRepository,
    private val libraryRepo: LibraryRepository
) : ViewModel() {
    private val bookId: Int = savedState["id"]!!
    var book by mutableStateOf<Book?>(null); private set
    var loading by mutableStateOf(true); private set

    init { viewModelScope.launch { try { book = bookRepo.getBook(bookId) } catch (_: Exception) {} finally { loading = false } } }

    fun addToLibrary() { viewModelScope.launch { try { libraryRepo.addToLibrary(bookId) } catch (_: Exception) {} } }
}
