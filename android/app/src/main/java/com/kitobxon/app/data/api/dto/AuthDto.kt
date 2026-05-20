package com.kitobxon.app.data.api.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Long,
    val email: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("is_admin") val isAdmin: Boolean,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
)

data class TokenDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("token_type") val tokenType: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String,
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String,
)
