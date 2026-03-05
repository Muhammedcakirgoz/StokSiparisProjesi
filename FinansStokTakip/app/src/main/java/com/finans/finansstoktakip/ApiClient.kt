package com.finans.finansstoktakip

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator için 10.0.2.2, fiziksel cihaz için PC'nizin Wi-Fi IP adresi
    private const val BASE_URL = "http://10.0.2.2:8080/"

    fun getClient(tokenManager: TokenManager): Retrofit {
        // Logları Logcat'te görmek için
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
