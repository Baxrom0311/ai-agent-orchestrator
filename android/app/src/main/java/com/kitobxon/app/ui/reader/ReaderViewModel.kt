package com.kitobxon.app.ui.reader

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.BuildConfig
import com.kitobxon.app.data.repository.LibraryRepository
import com.kitobxon.app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val libraryRepo: LibraryRepository,
    val tokenManager: TokenManager
) : ViewModel() {
    val bookId: Int = savedState["id"]!!
    val pdfUrl = "${BuildConfig.BASE_URL}books/$bookId/read"
    var currentPage by mutableStateOf(0); private set

    fun onPageChanged(page: Int) {
        currentPage = page
        viewModelScope.launch {
            try { libraryRepo.updateProgress(bookId, page = page) } catch (_: Exception) {}
        }
    }
}
