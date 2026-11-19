package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Payment
// import com.example.lasobremesa.data.network.LaSobremesaApiService // Descomenta cuando conectes la API

class PaymentRepository(
    // private val apiService: LaSobremesaApiService // Se inyectará cuando conectes la API
) {

    // Bandera para alternar fácilmente entre datos de prueba y la API real
    private val usarDatosDePago = true

    suspend fun obtenerMetodoPagoPorId(id: Int): Payment {
        return if (usarDatosDePago) {
            // Datos estáticos de prueba basados en el ejemplo de Swagger
            Payment(
                id = id,
                alias = "Tarjeta personal",
                brand = "VISA",
                lastFour = "4242",
                expMonth = 12,
                expYear = 2029,
                titular = "CAMILA ROJAS",
                default = true,
                expired = false
            )
        } else {
            // Llamada real a la API mediante Retrofit y mapeo a dominio
            // val response = apiService.obtenerMetodopagoPorId(id)
            // response.toDomain()
            throw NotImplementedError("API no conectada aún")
        }
    }
}