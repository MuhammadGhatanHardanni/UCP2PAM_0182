package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ApiErrorResponse
import com.google.gson.Gson
import okhttp3.ResponseBody
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false
    ) : ApiResult<Nothing>()
}

internal object ApiErrorParser {
    private val gson = Gson()

    fun parseError(errorBody: ResponseBody?, fallback: String): String {
        val raw = try {
            errorBody?.string()
        } catch (_: Exception) {
            null
        }
        if (raw.isNullOrBlank()) return fallback

        return try {
            val parsed = gson.fromJson(raw, ApiErrorResponse::class.java)
            when {
                !parsed.errors.isNullOrEmpty() -> {
                    parsed.errors.mapNotNull { it.msg }.joinToString("\n").ifBlank { fallback }
                }
                !parsed.message.isNullOrBlank() -> parsed.message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    fun mapException(e: Exception): ApiResult.Error {
        val message = when (e) {
            is IOException -> "Tidak dapat terhubung ke server. Pastikan backend aktif dan jaringan tersedia."
            else -> e.localizedMessage ?: "Terjadi kesalahan yang tidak terduga."
        }
        return ApiResult.Error(message = message)
    }
}
