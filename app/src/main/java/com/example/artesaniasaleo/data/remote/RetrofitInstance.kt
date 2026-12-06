package com.example.artesaniasaleo.data.remote

import com.example.artesaniasaleo.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton que contiene la configuración de Retrofit (Guía 14)
object RetrofitInstance {

    // URL base del backend. Viene de local.properties (api.url) a través de BuildConfig;
    // ver app/build.gradle.kts. Retrofit exige que termine en "/"
    val urlBase: String = if (BuildConfig.API_URL.endsWith("/")) BuildConfig.API_URL else BuildConfig.API_URL + "/"

    // by lazy: se instancia el servicio de la API una sola vez, la primera vez que se usa
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(urlBase)
            .addConverterFactory(GsonConverterFactory.create()) // convierte JSON <-> data class
            .build()
            .create(ApiService::class.java) // Retrofit implementa la interfaz ApiService
    }
}
