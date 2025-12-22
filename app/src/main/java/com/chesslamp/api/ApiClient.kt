package com.chesslamp.api

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.chesslamp.utils.PreferencesManager

object ApiClient {
    private const val DEFAULT_BASE_URL = "http://192.168.1.38:5000/" // Default Server IP
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()
    
    @Volatile
    private var retrofit: Retrofit? = null
    
    fun getApi(context: Context): ChessLampApi {
        val baseUrl = PreferencesManager.getServerUrl(context)
        val currentRetrofit = retrofit
        
        // Create new instance if URL changed or doesn't exist
        if (currentRetrofit == null || currentRetrofit.baseUrl().toString() != baseUrl) {
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        
        return retrofit!!.create(ChessLampApi::class.java)
    }
    
    fun updateBaseUrl(context: Context, baseUrl: String) {
        // Ensure URL ends with /
        val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        PreferencesManager.setServerUrl(context, url)
        // Invalidate current retrofit to force recreation on next getApi call
        retrofit = null
    }
}

