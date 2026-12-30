package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toDomain

// import com.example.lasobremesa.data.network.LaSobremesaApiService // Descomenta cuando conectes la API

class PaymentRepository(
    private val apiService: LaSobremesaApiService
) {
    suspend fun obtenerMetodosPago(): List<Payment> {
        return apiService.obtenerMetodosPago().map { it.toDomain()}
    }
}