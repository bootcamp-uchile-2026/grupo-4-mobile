package com.example.lasobremesa.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {
    // Usamos la IP exacta de tu servidor que sale en el navegador
    private const val BASE_URL = "http://13.184.190.150:3000/"

    val apiService: LaSobremesaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LaSobremesaApiService::class.java)
    }
}