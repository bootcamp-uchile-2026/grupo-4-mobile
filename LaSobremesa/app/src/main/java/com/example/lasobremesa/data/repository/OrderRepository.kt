package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.Order_Item
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toOrderItems
import com.example.lasobremesa.data.network.Mapper.toOrders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrderRepository(
    private val apiService: LaSobremesaApiService
) {
    suspend fun obtenerMiHistorialDePedidos(): Result<List<Order>> =
        withContext(Dispatchers.IO) {
            runCatching {
                apiService.obtenerMiHistorialDePedidos().toOrders()
            }
        }

    suspend fun obtenerDetallePedido(pedidoId: Int): Result<List<Order_Item>> =
        withContext(Dispatchers.IO) {
            runCatching {
                apiService.ObtenerItemsPedido(pedidoId).toOrderItems()
            }
        }
}
