package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    val isLoggedInFlow: Flow<Boolean> = tokenManager.tokenFlow.map { !it.isNullOrBlank() }
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow
    val emailFlow: Flow<String?> = tokenManager.emailFlow

    suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        return try {
            val response = apiService.login(
                LoginRequest(email = email.trim(), password = password)
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.token.isNotBlank()) {
                    tokenManager.saveSession(
                        token = body.token,
                        userId = body.user.id,
                        username = body.user.username,
                        email = email.trim()
                    )
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Respons login dari server tidak lengkap.", response.code())
                }
            } else {
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    "Email atau password salah."
                )
                ApiResult.Error(message = msg, code = response.code())
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Respons registrasi kosong.", response.code())
                }
            } else {
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    "Registrasi gagal. Periksa kembali data Anda."
                )
                ApiResult.Error(message = msg, code = response.code())
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
