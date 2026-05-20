package com.kitobxon.app.data.repository

import com.kitobxon.app.data.api.AuthApi
import com.kitobxon.app.data.api.dto.LoginRequest
import com.kitobxon.app.data.api.dto.RegisterRequest
import com.kitobxon.app.data.local.TokenStore
import com.kitobxon.app.data.mapper.toDomain
import com.kitobxon.app.domain.model.User
import com.kitobxon.app.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
) : AuthRepository {

    override val isAuthenticated: Flow<Boolean> =
        tokenStore.accessTokenFlow.map { !it.isNullOrBlank() }

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        val tokens = authApi.login(LoginRequest(email.trim().lowercase(), password))
        tokenStore.save(tokens.accessToken, tokens.refreshToken)
        authApi.me().toDomain()
    }

    override suspend fun register(email: String, password: String, fullName: String): Result<User> =
        runCatching {
            authApi.register(RegisterRequest(email.trim().lowercase(), password, fullName.trim())).toDomain()
        }

    override suspend fun me(): Result<User> = runCatching { authApi.me().toDomain() }

    override suspend fun logout() {
        runCatching { authApi.logout() }
        tokenStore.clear()
    }
}
