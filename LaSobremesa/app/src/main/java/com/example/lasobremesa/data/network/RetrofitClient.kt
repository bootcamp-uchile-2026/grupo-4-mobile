package com.example.lasobremesa.data.network

import okhttp3.OkHttpClient
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // TODO: Quitar o reemplazar este token de prueba cuando exista login real
    private const val DEBUG_BEARER_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOjYsImVtYWlsIjoiZnJhbmNpc2NvdGFwaWFyb3phc0BnbWFpbC5jb20iLCJyb2xlIjoiQURNSU4iLCJpYXQiOjE3OTY5MzY2NTgsImV4cCI6MTc5Njk0Mzg1OH0.UIi3hsb4VrzzD8JzNPQQ_vpIOdHRQ0NJdeG0X4iXE14"
        //"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOjYsImVtYWlsIjoiZnJhbmNpc2NvdGFwaWFyb3phc0BnbWFpbC5jb20iLCJyb2xlIjoiQURNSU4iLCJpYXQiOjE3OTY5MzY0MzcsImV4cCI6MTc5Njk0MzYzN30.Ytq_p0u8vSlbSRlQw5mROxLg1FlFg9JapfYFz7DxxJI"

    private const val BASE_URL = "https://13-184-190-150.sslip.io/"

    private val okHttpClient: OkHttpClient by lazy {
        val token =
            DEBUG_BEARER_TOKEN.trim()
        OkHttpClient.Builder()
             .addInterceptor { chain ->
                  val requestBuilder = chain.request().newBuilder()
                  if (token.isNotEmpty()) {
                          requestBuilder.addHeader("Authorization", "Bearer $token")
                  }
                  chain.proceed(requestBuilder.build())
             }
      //       .addInterceptor(loggingInterceptor)
             .build()
    }

    fun buildImageUrl(route: String?): String? {
        if (route.isNullOrBlank()) return null
        if (route.startsWith("http://") || route.startsWith("https://")) return route
        val base = BASE_URL.trimEnd('/')
        val cleanRoute = if (route.startsWith("/")) route else "/$route"
        return "$base$cleanRoute"
    }

    val apiService: LaSobremesaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LaSobremesaApiService::class.java)
    }
}
