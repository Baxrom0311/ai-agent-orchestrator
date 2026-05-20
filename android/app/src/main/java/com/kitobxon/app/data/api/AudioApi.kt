package com.kitobxon.app.data.api

import com.kitobxon.app.data.api.dto.AudioDto
import com.kitobxon.app.data.api.dto.AudioProgressDto
import com.kitobxon.app.data.api.dto.AudioProgressUpdateDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface AudioApi {
    @GET("books/{bookId}/audio")
    suspend fun metadata(@Path("bookId") bookId: Long): AudioDto

    @GET("books/{bookId}/audio/progress")
    suspend fun progress(@Path("bookId") bookId: Long): AudioProgressDto

    @PUT("books/{bookId}/audio/progress")
    suspend fun saveProgress(
        @Path("bookId") bookId: Long,
        @Body body: AudioProgressUpdateDto,
    ): AudioProgressDto
}
