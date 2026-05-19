package com.kitobxon.app.data.api

import retrofit2.http.*

data class BookDto(
    val id: Int,
    val title: String,
    val author: String,
    val description: String?,
    val cover_path: String?,
    val cover_url: String?,
    val file_path: String?,
    val file_type: String?,
    val total_pages: Int?,
    val category_id: Int?,
    val category: CategoryDto?,
    val tags: List<String>,
    val created_at: String,
    val updated_at: String
)

data class CategoryDto(val id: Int, val name: String, val description: String?, val created_at: String)

data class BookListResponse(val items: List<BookDto>, val total: Int, val skip: Int, val limit: Int)

interface BooksApi {
    @GET("books")
    suspend fun getBooks(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): BookListResponse

    @GET("books/{id}")
    suspend fun getBook(@Path("id") id: Int): BookDto

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>
}
