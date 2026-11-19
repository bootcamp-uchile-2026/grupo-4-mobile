// LaSobremesa
// Define estructura de ordenes = pedidos
//
package com.example.lasobremesa.data.model

data class Order_Item(
    val productoId: Int,
    val productName: String,
    val priceUnit: Int,
    val cantidad: Int,
    val subtotal: Int,
    val image: Int // agregado
)
data class Order(
    val id: Int,
    val usuarioId: Int,
    val items: List<Order_Item>,
    val totalItems: Int,
    val totalPrice: Int,
    val estado: String,
    val date: String,
)

data class Detail_Order(
    val id: Int,
    val pedidoId: Int,
    val itemId: Int,
    val cantidad: Int
)

data class Status_Order(
    val id: Int,
    val pedidoId: Int,
    val estadoNuevo: String
)

