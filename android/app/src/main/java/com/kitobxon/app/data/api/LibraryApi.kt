package com.kitobxon.app.data.api

import retrofit2.http.*

data class LibraryItemDto(
    val id: Int,
    val book_id: Int,
    val book: BookDto?,
    val status: String,
    val is_favorite: Boolean,
    val current_page: Int?,
    val audio_position: Int?
)

data class AddToLibraryRequest(val book_id: Int)
data class UpdateProgressRequest(val current_page: Int?, val audio_position: Int?)

interface LibraryApi {
    @GET("library")
    suspend fun getLibrary(@Query("status") status: String? = null): List<LibraryItemDto>

    @POST("library")
    suspend fun addToLibrary(@Body body: AddToLibraryRequest): LibraryItemDto

    @PUT("library/{id}/progress")
    suspend fun updateProgress(@Path("id") id: Int, @Body body: UpdateProgressRequest): LibraryItemDto

    @DELETE("library/{id}")
    suspend fun removeFromLibrary(@Path("id") id: Int)
}
