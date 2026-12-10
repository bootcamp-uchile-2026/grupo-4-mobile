package com.example.lasobremesa.data.repository

import android.util.Log
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toOrder
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.data.session.UserSessionManager
import kotlin.Int


class OrderRepository {
    // Si necesitas usar la API después, déjalo preparado:
     private val apiService: LaSobremesaApiService = RetrofitClient.apiService
    private val sessionManager: UserSessionManager = SessionProvider.userSessionManager
    suspend fun obtenerPedidoPorId(userId: Int? = sessionManager.currentUserId): Order? {
        val targetId = requireNotNull(userId) { "no hay usuario"}
        return try {
            apiService.ObtenerPedidoPorId(targetId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    suspend fun obtenerPedidos(): List<Order> {
            return try {
                apiService.obtenerPedidos()
                    .map { it.toOrder()}
                    .also {android.util.Log.d("pedido", "Leyo pedido: cantidad=${it.size}, ids=${it.map {order -> order.id }}")}
            } catch (e: Exception) {
                Log.e("pedido", "Error: ${e.message}", e)
                emptyList()
            }
     }
}
