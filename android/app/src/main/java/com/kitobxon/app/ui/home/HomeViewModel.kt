package com.kitobxon.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.domain.model.Book
import com.kitobxon.app.domain.model.Category
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val books: List<Book> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val search: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun onSearchChange(value: String) {
        _state.update { it.copy(search = value) }
    }

    fun submitSearch() = refresh()

    fun selectCategory(id: Long?) {
        _state.update { it.copy(selectedCategoryId = id) }
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val cats = categoryRepository.list().getOrDefault(emptyList())
            val s = _state.value
            bookRepository.list(
                skip = 0,
                limit = 50,
                search = s.search.ifBlank { null },
                categoryId = s.selectedCategoryId,
            )
                .onSuccess { books ->
                    _state.update { it.copy(loading = false, books = books, categories = cats) }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            categories = cats,
                            error = err.localizedMessage ?: "Yuklab bo'lmadi",
                        )
                    }
                }
        }
    }
}
