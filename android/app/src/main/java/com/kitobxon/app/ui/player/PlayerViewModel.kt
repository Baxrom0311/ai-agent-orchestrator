package com.kitobxon.app.ui.player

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
class PlayerViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val libraryRepo: LibraryRepository,
    val tokenManager: TokenManager
) : ViewModel() {
    val bookId: Int = savedState["id"]!!
    val streamUrl = "${BuildConfig.BASE_URL}books/$bookId/audio/stream"
    var playing by mutableStateOf(false); private set
    var position by mutableStateOf(0L); private set
    var duration by mutableStateOf(0L); private set

    fun togglePlay() { playing = !playing }
    fun seekTo(pos: Long) { position = pos }

    fun saveProgress() {
        viewModelScope.launch {
            try { libraryRepo.updateProgress(bookId, audioPos = (position / 1000).toInt()) } catch (_: Exception) {}
        }
    }
}
