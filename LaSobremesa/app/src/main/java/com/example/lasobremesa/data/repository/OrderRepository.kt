package com.example.lasobremesa.data.repository

import com.example.lasobremesa.R
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.Order_Item
import kotlin.Int


class OrderRepository {
    // Si necesitas usar la API después, déjalo preparado:
    // private val apiService = RetrofitClient.apiService
       fun obtenerPedidos(): List<Order> {
        // Datos ficticios siguiendo la misma lógica de lista estática
        return listOf(
            Order(
                id = 12345,
                usuarioId = 1,
                items = listOf(
                    Order_Item(
                        productoId = 1, productName = "Queso Mantecoso", priceUnit = 7000,
                        cantidad = 3, subtotal = 21000, image = R.drawable.img_queso_maduro
                    )
                ),
                totalItems = 1,
                totalPrice = 21000,
                estado = "En preparación",
                date = "22 ago 2026"
            ),
            Order(
                id = 5555,
                usuarioId = 1,
                items = listOf(
                    Order_Item(
                        productoId = 2, productName = "Vino Orgánico", priceUnit = 9000,
                        cantidad = 1, subtotal = 9000, image = R.drawable.img_vino
                    )
                ),
                totalItems = 1,
                totalPrice = 9000,
                estado = "En preparación",
                date = "12 nov 2026"
            ),
            Order(
                id = 12098,
                usuarioId = 1,
                items = listOf(
                    Order_Item(
                        productoId = 3, productName = "Aceite Oliva", priceUnit = 12000,
                        cantidad = 1, subtotal = 12000, image = R.drawable.img_aceite
                    ),
                    Order_Item(
                        productoId = 2, productName = "Mermelada Frambuesa", priceUnit = 4000,
                        cantidad = 1, subtotal = 4000, image = R.drawable.img_merm_frambuesa
                    )
                ),
                totalItems = 2,
                totalPrice = 16000,
                estado = "Entregado",
                date = "8 jul 2026"
            )
        )
    }
        /*
        // Código real para cuando quieras volver a llamarlo desde la red:
        return try {
            apiService.obtenerPedidos()
        } catch (e: Exception) {
            emptyList()
        }
        */

    suspend fun obtenerPedidoPorId(id: Int): Order? {
        return obtenerPedidos().find {it.id == id}
    }
    /*
        return try {
            apiService.ObtenerPedidoPorId(id)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }*/
}



