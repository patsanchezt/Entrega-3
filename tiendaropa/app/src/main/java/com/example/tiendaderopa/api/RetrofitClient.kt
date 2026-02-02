package com.example.tiendaderopa.api

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton para configurar y proveer la instancia de Retrofit
 * 
 * CONFIGURACIÓN:
 * La URL base se obtiene automáticamente de NetworkConfig.kt
 * Para cambiar el ambiente (VS Code, Emulador, etc.), edita NetworkConfig.kt
 */
object RetrofitClient {
    
    private const val TAG = "RetrofitClient"
    
    /**
     * URL Base de la API - Se obtiene dinámicamente de NetworkConfig
     */
    private val baseUrl: String
        get() = NetworkConfig.getBaseUrl()
    
    init {
        // Log de la configuración actual al inicializar
        Log.d(TAG, "=================================================")
        Log.d(TAG, "Retrofit Client Initialized")
        Log.d(TAG, "Environment: ${NetworkConfig.getCurrentEnvironment()}")
        Log.d(TAG, "Base URL: $baseUrl")
        Log.d(TAG, "Development Mode: ${NetworkConfig.isDevelopment()}")
        Log.d(TAG, "=================================================")
    }
    
    /**
     * Interceptor para logging de peticiones HTTP
     * Solo activo en modo desarrollo para mejor debugging
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (NetworkConfig.isDevelopment()) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.BASIC
        }
    }
    
    /**
     * Cliente OkHttp con configuración personalizada
     * Los timeouts se ajustan según el ambiente (desarrollo vs producción)
     */
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(NetworkConfig.getConnectionTimeout(), TimeUnit.SECONDS)
        .readTimeout(NetworkConfig.getReadTimeout(), TimeUnit.SECONDS)
        .writeTimeout(NetworkConfig.getWriteTimeout(), TimeUnit.SECONDS)
        .retryOnConnectionFailure(true) // Reintentar en caso de fallo
        .build()
    
    /**
     * Instancia de Retrofit configurada
     */
    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    /**
     * Servicio de API listo para usar
     */
    val apiService: ApiService by lazy {
        Log.d(TAG, "Creating ApiService instance...")
        retrofit.create(ApiService::class.java)
    }
    
    /**
     * Obtiene información de la configuración actual
     * Útil para debugging
     */
    fun getConfigInfo(): String {
        return """
            |Retrofit Configuration:
            |  Environment: ${NetworkConfig.getCurrentEnvironment()}
            |  Base URL: $baseUrl
            |  Development: ${NetworkConfig.isDevelopment()}
            |  Connect Timeout: ${NetworkConfig.getConnectionTimeout()}s
            |  Read Timeout: ${NetworkConfig.getReadTimeout()}s
            |  Write Timeout: ${NetworkConfig.getWriteTimeout()}s
        """.trimMargin()
    }
}
