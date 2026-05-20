package com.kitobxon.app.data.api

import com.kitobxon.app.data.api.dto.CategoryDto
import com.kitobxon.app.data.api.dto.TagDto
import retrofit2.http.GET

interface CategoryApi {
    @GET("categories")
    suspend fun list(): List<CategoryDto>

    @GET("tags")
    suspend fun listTags(): List<TagDto>
}
