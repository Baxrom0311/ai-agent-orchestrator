package com.kitobxon.app.data.api

import com.kitobxon.app.data.api.dto.BookDto
import com.kitobxon.app.data.api.dto.PaginatedDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BookApi {
    @GET("books")
    suspend fun list(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Long? = null,
        @Query("tag") tag: String? = null,
    ): PaginatedDto<BookDto>

    @GET("books/{id}")
    suspend fun get(@Path("id") id: Long): BookDto
}
