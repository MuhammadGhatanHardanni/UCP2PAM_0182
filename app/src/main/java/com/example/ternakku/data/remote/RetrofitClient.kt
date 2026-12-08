package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * Gunakan 10.0.2.2 untuk Android Emulator yang mengakses localhost komputer host.
     * Jika memakai HP fisik via USB, jalankan `adb reverse tcp:3000 tcp:3000` lalu gunakan
     * http://127.0.0.1:3000/api/v1/ atau IP Wi-Fi komputer (mis. http://192.168.1.x:3000/api/v1/).
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun createApiService(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
