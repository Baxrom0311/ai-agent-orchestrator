package com.kitobxon.app.ui.player

import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.kitobxon.app.di.ApplicationScope
import com.kitobxon.app.domain.model.AudioMetadata
import com.kitobxon.app.domain.repository.AudioRepository
import com.kitobxon.app.ui.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val metadata: AudioMetadata? = null,
    val isPlaying: Boolean = false,
    val positionSeconds: Double = 0.0,
    val durationSeconds: Double = 0.0,
    val loading: Boolean = true,
    val error: String? = null,
)

@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val audioRepository: AudioRepository,
    @ApplicationScope private val applicationScope: CoroutineScope,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val bookId: Long = savedStateHandle.get<Long>(Route.Player.ARG_BOOK_ID)
        ?: error("Missing bookId")

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var progressSaveJob: Job? = null

    init {
        connect()
        loadMetadata()
    }

    private fun connect() {
        val token = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        future.addListener({
            controller = future.get()
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.update { it.copy(isPlaying = isPlaying) }
                    if (isPlaying) startPeriodicSave() else stopPeriodicSave()
                }
            })
            // Poll position so the UI doesn't need to subscribe to native callbacks.
            viewModelScope.launch {
                while (true) {
                    val ctrl = controller ?: break
                    val pos = ctrl.currentPosition / 1000.0
                    val dur = (ctrl.duration.takeIf { it > 0 } ?: 0L) / 1000.0
                    _state.update { it.copy(positionSeconds = pos, durationSeconds = dur) }
                    delay(1_000)
                }
            }
        }, MoreExecutors.directExecutor())
    }

    private fun loadMetadata() {
        viewModelScope.launch {
            audioRepository.metadata(bookId)
                .onSuccess { metadata ->
                    _state.update { it.copy(loading = false, metadata = metadata, durationSeconds = metadata.durationSeconds) }
                    val savedPos = audioRepository.loadProgress(bookId).getOrDefault(0.0)
                    val item = MediaItem.Builder()
                        .setUri(metadata.streamUrl)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle("Kitobxon audio")
                                .build(),
                        )
                        .build()
                    controller?.let { ctrl ->
                        ctrl.setMediaItem(item, (savedPos * 1000).toLong())
                        ctrl.prepare()
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = err.localizedMessage ?: "Audio yuklab bo'lmadi",
                        )
                    }
                }
        }
    }

    fun togglePlay() {
        val ctrl = controller ?: return
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun seekTo(seconds: Double) {
        controller?.seekTo((seconds * 1000).toLong())
    }

    /**
     * While the player is playing we save progress every [PROGRESS_SAVE_MS] on
     * the application scope so the network call survives the user backing out
     * of the player screen.
     */
    private fun startPeriodicSave() {
        if (progressSaveJob?.isActive == true) return
        progressSaveJob = applicationScope.launch {
            while (true) {
                delay(PROGRESS_SAVE_MS)
                val pos = controller?.currentPosition ?: break
                if (pos < 0) continue
                runCatching { audioRepository.saveProgress(bookId, pos / 1000.0) }
            }
        }
    }

    private fun stopPeriodicSave() {
        progressSaveJob?.cancel()
        progressSaveJob = null
    }

    /** One-shot save (called on explicit pauses / navigation). */
    fun saveProgress() {
        val pos = controller?.currentPosition ?: return
        if (pos < 0) return
        applicationScope.launch {
            audioRepository.saveProgress(bookId, pos / 1000.0)
        }
    }

    override fun onCleared() {
        val pos = controller?.currentPosition ?: -1L
        progressSaveJob?.cancel()
        if (pos >= 0) {
            // applicationScope + NonCancellable so the final save isn't
            // dropped when the ViewModel scope is torn down.
            applicationScope.launch(NonCancellable) {
                audioRepository.saveProgress(bookId, pos / 1000.0)
            }
        }
        controller?.release()
        controller = null
        super.onCleared()
    }

    companion object {
        private const val PROGRESS_SAVE_MS = 5_000L
    }
}
