package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toDomain

class SuscripcionRepository(
    private val apiService: LaSobremesaApiService
) {
    suspend fun getSubscriptions(): Result<List<Subscription>> {
        return runCatching {
            apiService.obtenerSuscripciones().map { it.toDomain() }
        }
    }

    suspend fun getSubscriptionById(id: String): Result<Subscription> {
        return runCatching {
            apiService.obtenerSuscripcionPorId(id).toDomain()
        }
    }
}

