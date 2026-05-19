package com.kitobxon.app.ui.home

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.repository.BookRepository
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repo: BookRepository) : ViewModel() {
    var books by mutableStateOf<List<Book>>(emptyList()); private set
    var categories by mutableStateOf<List<Category>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var search by mutableStateOf("")
    var selectedCategory by mutableStateOf<Int?>(null)

    init { load(); loadCategories() }

    fun load() {
        viewModelScope.launch {
            loading = true
            try { books = repo.fetchBooks(search = search.ifBlank { null }, categoryId = selectedCategory) }
            catch (_: Exception) {}
            finally { loading = false }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try { categories = repo.getCategories() } catch (_: Exception) {}
        }
    }
}
