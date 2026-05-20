package com.kitobxon.app.data.api

import com.kitobxon.app.data.api.dto.LoginRequest
import com.kitobxon.app.data.api.dto.RefreshRequest
import com.kitobxon.app.data.api.dto.RegisterRequest
import com.kitobxon.app.data.api.dto.TokenDto
import com.kitobxon.app.data.api.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): UserDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenDto

    @POST("auth/logout")
    suspend fun logout()

    @GET("auth/me")
    suspend fun me(): UserDto
}
