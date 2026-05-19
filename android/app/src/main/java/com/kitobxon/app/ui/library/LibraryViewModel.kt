package com.kitobxon.app.ui.library

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.repository.LibraryRepository
import com.kitobxon.app.domain.model.LibraryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(private val repo: LibraryRepository) : ViewModel() {
    var items by mutableStateOf<List<LibraryItem>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var filter by mutableStateOf<String?>(null)

    init { load() }

    fun load() {
        viewModelScope.launch {
            loading = true
            try { items = repo.getLibrary(filter) } catch (_: Exception) {}
            finally { loading = false }
        }
    }
}
