package com.example.snoopkick.api

import android.os.Build
import com.example.snoopkick.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {

    private const val EMULATOR_BASE_URL = "http://10.0.2.2/snoopkick/api/"

    private val BASE_URL: String by lazy {
        if (isRunningOnEmulator()) {
            EMULATOR_BASE_URL
        } else {
            BuildConfig.API_BASE_URL.trim().takeIf { it.isNotEmpty() }?.let {
                require(it.startsWith("http://") || it.startsWith("https://")) {
                    "SNOOPKICK_BASE_URL harus diawali http:// atau https://."
                }
                it.ensureTrailingSlash()
            } ?: error(
                "Atur SNOOPKICK_BASE_URL di snoopandroid/local.properties " +
                    "untuk menghubungkan perangkat fisik ke server API."
            )
        }
    }

    private fun String.ensureTrailingSlash(): String {
        return if (endsWith("/")) this else "$this/"
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun isRunningOnEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for x86") ||
            Build.MANUFACTURER.contains("Genymotion") ||
            (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
