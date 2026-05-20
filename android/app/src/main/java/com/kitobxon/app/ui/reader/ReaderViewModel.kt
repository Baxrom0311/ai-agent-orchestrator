package com.kitobxon.app.ui.reader

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.api.BaseUrlProvider
import com.kitobxon.app.di.ApplicationScope
import com.kitobxon.app.domain.repository.BookRepository
import com.kitobxon.app.domain.repository.LibraryRepository
import com.kitobxon.app.ui.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Loads a book file (PDF) for the system PdfRenderer.
 *
 * The `/api/books/{id}/read` endpoint requires the bearer token; we therefore
 * download via the authenticated OkHttp client to a private cache file and
 * expose its absolute path. The composable opens it with PdfRenderer.
 */
data class ReaderUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val localFilePath: String? = null,
    val unsupported: Boolean = false,
    val totalPages: Int = 0,
    val currentPage: Int = 0,
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val okHttpClient: OkHttpClient,
    private val baseUrlProvider: BaseUrlProvider,
    private val bookRepository: BookRepository,
    private val libraryRepository: LibraryRepository,
    @ApplicationScope private val applicationScope: CoroutineScope,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val bookId: Long = savedStateHandle.get<Long>(Route.Reader.ARG_BOOK_ID)
        ?: error("Missing bookId")

    private val _state = MutableStateFlow(ReaderUiState())
    val state: StateFlow<ReaderUiState> = _state.asStateFlow()

    /** Pending debounced save job; cancelled and replaced on every page change. */
    private var saveJob: Job? = null

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            // 1) fetch metadata so we can decide PDF vs other formats
            val bookResult = bookRepository.get(bookId)
            val book = bookResult.getOrNull()
            if (book == null) {
                _state.update { it.copy(loading = false, error = "Kitob topilmadi") }
                return@launch
            }
            val type = book.fileType?.lowercase()
            if (type != "pdf") {
                _state.update { it.copy(loading = false, unsupported = true) }
                return@launch
            }

            // 2) download via authenticated OkHttp to private cache.
            //    Cache filename includes a fingerprint derived from file_path so a
            //    re-upload by the admin (which mints a new UUID-based path on the
            //    backend) invalidates this cache and triggers a fresh download.
            val url = "${baseUrlProvider.url}books/$bookId/read"
            val fingerprint = fingerprintFor(book.filePath)
            val cacheFile = File(appContext.cacheDir, "book_${bookId}_${fingerprint}.pdf")
            try {
                if (!cacheFile.exists() || cacheFile.length() == 0L) {
                    // Sweep stale caches for this same book before writing a new one.
                    pruneStaleCacheFiles(keep = cacheFile)
                    withContext(Dispatchers.IO) {
                        val request = Request.Builder().url(url).get().build()
                        okHttpClient.newCall(request).execute().use { resp ->
                            if (!resp.isSuccessful) {
                                throw IllegalStateException("HTTP ${resp.code}")
                            }
                            val body = resp.body ?: throw IllegalStateException("Empty body")
                            cacheFile.outputStream().use { out -> body.byteStream().copyTo(out) }
                        }
                    }
                }
            } catch (t: Throwable) {
                _state.update { it.copy(loading = false, error = t.localizedMessage ?: "Yuklab bo'lmadi") }
                return@launch
            }

            // 3) restore last page from library (best effort)
            val savedPage = libraryRepository.list(status = null, skip = 0, limit = 200)
                .getOrNull()
                ?.firstOrNull { it.bookId == bookId }
                ?.currentPage
                ?: 0

            _state.update {
                it.copy(
                    loading = false,
                    localFilePath = cacheFile.absolutePath,
                    currentPage = savedPage.coerceAtLeast(0),
                )
            }
        }
    }

    fun onPagesLoaded(total: Int) {
        _state.update { it.copy(totalPages = total) }
    }

    fun onPageChanged(page: Int) {
        _state.update { it.copy(currentPage = page) }
        scheduleDebouncedSave(page)
    }

    /**
     * Coalesces rapid page flips into a single save call. Cancels any pending
     * save and schedules a new one after [DEBOUNCE_MS]. Runs on the
     * application-scoped IO dispatcher so a save in flight when the user
     * navigates away still completes.
     */
    private fun scheduleDebouncedSave(page: Int) {
        if (page < 0) return
        saveJob?.cancel()
        saveJob = applicationScope.launch {
            delay(DEBOUNCE_MS)
            libraryRepository.setProgress(bookId, page)
        }
    }

    /** Manually flush — used when the user backs out of the reader. */
    fun saveProgress() {
        val page = _state.value.currentPage
        if (page < 0) return
        saveJob?.cancel()
        saveJob = applicationScope.launch {
            libraryRepository.setProgress(bookId, page)
        }
    }

    override fun onCleared() {
        val page = _state.value.currentPage
        saveJob?.cancel()
        if (page >= 0) {
            // applicationScope outlives this ViewModel; NonCancellable guards
            // against the (rare) case the application scope itself is being
            // torn down during process death.
            applicationScope.launch(NonCancellable) {
                libraryRepository.setProgress(bookId, page)
            }
        }
        super.onCleared()
    }

    /**
     * Stable, short fingerprint for [filePath]. Used in the cache filename so
     * a re-upload (which changes filePath on the backend) invalidates the
     * locally cached PDF. Falls back to a constant when filePath is null
     * (legacy rows) — those will simply not auto-invalidate, matching prior
     * behavior.
     */
    private fun fingerprintFor(filePath: String?): String {
        if (filePath.isNullOrBlank()) return "v0"
        // Java's String.hashCode is stable across JVM versions and produces
        // a 32-bit int; render unsigned hex to avoid any "-" in filenames.
        val h = filePath.hashCode().toLong() and 0xFFFFFFFFL
        return h.toString(16).padStart(8, '0')
    }

    /**
     * Removes any previously-downloaded `book_{bookId}_*.pdf` files that
     * don't match the active cache file. Keeps cache-dir size bounded after
     * repeated re-uploads.
     */
    private fun pruneStaleCacheFiles(keep: File) {
        val dir = appContext.cacheDir ?: return
        val prefix = "book_${bookId}_"
        runCatching {
            dir.listFiles { f ->
                f.isFile &&
                    f.name.startsWith(prefix) &&
                    f.name.endsWith(".pdf") &&
                    f.name != keep.name
            }?.forEach { it.delete() }
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 1_000L
    }
}
