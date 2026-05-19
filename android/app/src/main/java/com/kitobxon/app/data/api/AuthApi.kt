package com.kitobxon.app.data.api

import retrofit2.http.*

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val full_name: String)
data class TokenResponse(val access_token: String, val refresh_token: String, val token_type: String)
data class UserResponse(val id: Int, val email: String, val full_name: String, val is_admin: Boolean, val created_at: String, val updated_at: String)

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): TokenResponse

    @GET("auth/me")
    suspend fun getMe(): UserResponse
}
