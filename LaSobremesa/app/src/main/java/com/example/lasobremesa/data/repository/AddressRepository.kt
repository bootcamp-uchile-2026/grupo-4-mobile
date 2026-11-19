package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Datos_despacho
// import com.example.lasobremesa.data.network.DireccionApiService // Descomenta cuando importes tu servicio

class AddressRepository(
    // private val apiService: DireccionApiService // Se inyectará cuando conectes la API
) {

    // Bandera para alternar fácilmente entre datos de prueba y la API real
    private val usarDatosDePrueba = true

    suspend fun obtenerDireccion(id: Int): Datos_despacho {
        return if (usarDatosDePrueba) {
            // Datos estáticos de prueba mientras la base de datos se conecta
            Datos_despacho(
                id = id,
                usuarioId = 1,
                street = "Av. El Bosque",
                number = "123",
                commune = "Providencia",
                city = "Santiago",
                region = "Región Metropolitana"
            )
        } else {
            // Llamada real a la API mediante Retrofit (suspender corrutina)
            // apiService.obtenerDireccionPorId(id)
            throw NotImplementedError("API no conectada aún")
        }
    }
}