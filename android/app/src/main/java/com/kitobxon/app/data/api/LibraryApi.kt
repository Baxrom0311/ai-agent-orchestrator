package com.kitobxon.app.data.api

import com.kitobxon.app.data.api.dto.LibraryEntryDto
import com.kitobxon.app.data.api.dto.LibraryStatusUpdateDto
import com.kitobxon.app.data.api.dto.PaginatedDto
import com.kitobxon.app.data.api.dto.ReadingProgressUpdateDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LibraryApi {
    @GET("library")
    suspend fun list(
        @Query("status") status: String? = null,
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20,
    ): PaginatedDto<LibraryEntryDto>

    @GET("library/favorites")
    suspend fun favorites(): List<LibraryEntryDto>

    @POST("library/{bookId}")
    suspend fun add(@Path("bookId") bookId: Long): LibraryEntryDto

    @DELETE("library/{bookId}")
    suspend fun remove(@Path("bookId") bookId: Long)

    @PUT("library/{bookId}/status")
    suspend fun updateStatus(
        @Path("bookId") bookId: Long,
        @Body body: LibraryStatusUpdateDto,
    ): LibraryEntryDto

    @PUT("library/{bookId}/progress")
    suspend fun updateProgress(
        @Path("bookId") bookId: Long,
        @Body body: ReadingProgressUpdateDto,
    ): LibraryEntryDto
}
