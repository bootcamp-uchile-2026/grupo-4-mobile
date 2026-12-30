package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.data.session.UserSessionManager
// ajusta los imports de Datos_despacho, LaSobremesaApiService y RetrofitClient según tu paquete

class AddressRepository(
    private val apiService: LaSobremesaApiService = RetrofitClient.apiService,
    private val sessionManager: UserSessionManager = SessionProvider.userSessionManager
) {
   /* suspend fun obtenerDireccion(id: Int? = sessionManager.currentUserId): Address {
        val targetId = requireNotNull(id) { "No hay un ID disponible para consultar la dirección" }
        return apiService.obtenerDireccionPorId(targetId)
    }*/

    // Obtiene todas las direcciones del usuario autenticado (la predeterminada viene primero)
    suspend fun obtenerMisDirecciones(): List<Address> {
        return apiService.obtenerMisDirecciones().map { it.toDomain() }
    }
    // Si en algún pantalla (como OrderDetailScreen) solo necesitas la dirección principal:
    suspend fun obtenerDireccionPrincipal(): Address? {
        val direcciones = obtenerMisDirecciones()
        return direcciones.firstOrNull { it.esPredeterminado } ?: direcciones.firstOrNull()
    }
}
