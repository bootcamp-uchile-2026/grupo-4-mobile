//LaSobremesa
//
package com.example.lasobremesa.data.network

import com.example.lasobremesa.data.session.SessionProvider
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // TODO: Quitar o reemplazar este token de prueba cuando exista login real
    //private const val DEBUG_BEARER_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOjYsImVtYWlsIjoiZnJhbmNpc2NvdGFwaWFyb3phc0BnbWFpbC5jb20iLCJyb2xlIjoiQURNSU4iLCJpYXQiOjE3OTY5ODczMzYsImV4cCI6MTc5Njk5NDUzNn0.FbZ5EDGIHwY24Y-TgTD_nIVme4Fv2BLEdq_Ks5GO2R4"

    private const val BASE_URL = "https://13-184-190-150.sslip.io/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
             .addInterceptor { chain ->
                 val token = SessionProvider.userSessionManager.token?.trim().orEmpty()
                  val requestBuilder = chain.request().newBuilder()
                  if (token.isNotEmpty()) {
                          requestBuilder.addHeader("Authorization", "Bearer $token")
                  }
                  chain.proceed(requestBuilder.build())
             }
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
