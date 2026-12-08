package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val tokenManager: TokenManager by lazy {
        TokenManager(appContext)
    }

    val apiService: ApiService by lazy {
        RetrofitClient.createApiService(tokenManager)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService, tokenManager)
    }
}
