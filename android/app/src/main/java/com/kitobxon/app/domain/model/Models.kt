package com.kitobxon.app.domain.model

data class User(
    val id: Long,
    val email: String,
    val fullName: String,
    val isAdmin: Boolean,
)

data class Category(
    val id: Long,
    val name: String,
    val description: String?,
)

data class Book(
    val id: Long,
    val title: String,
    val author: String,
    val description: String?,
    val coverUrl: String?,
    val filePath: String?,
    val fileType: String?,
    val totalPages: Int?,
    val category: Category?,
    val tags: List<String>,
    val hasAudio: Boolean,
)

enum class ReadingStatus(val wire: String) {
    WantToRead("want_to_read"),
    Unread("unread"),
    Reading("reading"),
    Completed("completed");

    companion object {
        fun fromWire(value: String?): ReadingStatus =
            entries.firstOrNull { it.wire == value } ?: Unread
    }
}

data class LibraryEntry(
    val id: Long,
    val bookId: Long,
    val status: ReadingStatus,
    val isFavorite: Boolean,
    val currentPage: Int,
    val book: Book?,
)

data class AudioMetadata(
    val id: Long,
    val bookId: Long,
    val durationSeconds: Double,
    val format: String,
    val bitrate: Int?,
    val fileSize: Long,
    /** Streaming URL (relative to API base) for the audio file. */
    val streamUrl: String,
)
