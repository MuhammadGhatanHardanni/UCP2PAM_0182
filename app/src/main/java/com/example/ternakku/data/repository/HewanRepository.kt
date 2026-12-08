package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private suspend fun handleUnauthorizedIfNeeded(code: Int): Boolean {
        val unauthorized = code == 401 || code == 403
        if (unauthorized) {
            tokenManager.clearSession()
        }
        return unauthorized
    }

    suspend fun getAllHewan(): ApiResult<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.data.orEmpty())
            } else {
                val isUnauth = handleUnauthorizedIfNeeded(response.code())
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    if (isUnauth) "Sesi berakhir. Silakan login kembali." else "Gagal memuat katalog hewan."
                )
                ApiResult.Error(msg, response.code(), isUnauthorized = isUnauth)
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) {
                    ApiResult.Success(item)
                } else {
                    ApiResult.Error("Data hewan tidak ditemukan.", response.code())
                }
            } else {
                val isUnauth = handleUnauthorizedIfNeeded(response.code())
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    if (isUnauth) "Sesi berakhir. Silakan login kembali." else "Data hewan tidak ditemukan."
                )
                ApiResult.Error(msg, response.code(), isUnauthorized = isUnauth)
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                val created = response.body()?.data
                if (created != null) {
                    ApiResult.Success(created)
                } else {
                    ApiResult.Error("Gagal membaca data hewan yang ditambahkan.", response.code())
                }
            } else {
                val isUnauth = handleUnauthorizedIfNeeded(response.code())
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    if (isUnauth) "Sesi berakhir. Silakan login kembali." else "Gagal menambahkan data hewan."
                )
                ApiResult.Error(msg, response.code(), isUnauthorized = isUnauth)
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) {
                    ApiResult.Success(updated)
                } else {
                    ApiResult.Error("Gagal membaca data hewan yang diperbarui.", response.code())
                }
            } else {
                val isUnauth = handleUnauthorizedIfNeeded(response.code())
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    if (isUnauth) "Sesi berakhir. Silakan login kembali." else "Gagal memperbarui data hewan."
                )
                ApiResult.Error(msg, response.code(), isUnauthorized = isUnauth)
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.message ?: "Data hewan berhasil dihapus")
            } else {
                val isUnauth = handleUnauthorizedIfNeeded(response.code())
                val msg = ApiErrorParser.parseError(
                    response.errorBody(),
                    if (isUnauth) "Sesi berakhir. Silakan login kembali." else "Gagal menghapus data hewan."
                )
                ApiResult.Error(msg, response.code(), isUnauthorized = isUnauth)
            }
        } catch (e: Exception) {
            ApiErrorParser.mapException(e)
        }
    }
}
