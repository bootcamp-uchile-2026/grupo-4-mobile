package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.data.session.UserSessionManager
// ajusta los imports de Datos_despacho, LaSobremesaApiService y RetrofitClient según tu paquete

class AddressRepository(
    private val apiService: LaSobremesaApiService = RetrofitClient.apiService,
    private val sessionManager: UserSessionManager = SessionProvider.userSessionManager
) {
    suspend fun obtenerDireccion(id: Int? = sessionManager.currentUserId): Datos_despacho {
        val targetId = requireNotNull(id) { "No hay un ID disponible para consultar la dirección" }
        return apiService.obtenerDireccionPorId(targetId)
    }
}
