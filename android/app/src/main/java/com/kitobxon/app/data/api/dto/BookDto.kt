package com.kitobxon.app.data.api.dto

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    val id: Long,
    val name: String,
    val description: String?,
    @SerializedName("created_at") val createdAt: String,
)

data class TagDto(
    val id: Long,
    val name: String,
)

data class BookDto(
    val id: Long,
    val title: String,
    val author: String,
    val description: String?,
    @SerializedName("cover_path") val coverPath: String?,
    @SerializedName("cover_url") val coverUrl: String?,
    @SerializedName("file_path") val filePath: String?,
    @SerializedName("file_type") val fileType: String?,
    @SerializedName("total_pages") val totalPages: Int?,
    @SerializedName("category_id") val categoryId: Long?,
    val category: CategoryDto?,
    val tags: List<String> = emptyList(),
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
)

data class PaginatedDto<T>(
    val items: List<T> = emptyList(),
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0,
)

data class AudioDto(
    val id: Long,
    @SerializedName("book_id") val bookId: Long,
    @SerializedName("file_path") val filePath: String,
    @SerializedName("duration_seconds") val durationSeconds: Double,
    val format: String,
    val bitrate: Int?,
    @SerializedName("file_size") val fileSize: Long,
    @SerializedName("created_at") val createdAt: String,
)

data class AudioProgressDto(
    @SerializedName("position_seconds") val positionSeconds: Double,
    @SerializedName("updated_at") val updatedAt: String?,
)

data class AudioProgressUpdateDto(
    @SerializedName("position_seconds") val positionSeconds: Double,
)

data class LibraryEntryDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("book_id") val bookId: Long,
    val status: String,
    @SerializedName("is_favorite") val isFavorite: Boolean,
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_read_at") val lastReadAt: String?,
    @SerializedName("created_at") val createdAt: String,
    val book: BookDto?,
)

data class LibraryStatusUpdateDto(
    val status: String? = null,
    @SerializedName("is_favorite") val isFavorite: Boolean? = null,
)

data class ReadingProgressUpdateDto(
    @SerializedName("current_page") val currentPage: Int,
)
