// LaSobremesa
// Define estructura de ordenes = pedidos
//
package com.example.lasobremesa.data.model

data class Order_Item(
    val id: Int = 0,
    val productId: Int,
    val productName: String,
    val priceUnit: Int,
    val quantity: Int,
    val subtotal: Int
)
data class Order(
    val id: Int,
    val userId: Int = 0,
    val items: List<Order_Item> = emptyList(),
    val totalItems: Int,
    val totalPrice: Int,
    val status: String,
    val date: String
)

data class OrderDetail(
    val id: Int,
    val orderId: Int,
    val itemId: Int,
    val quantity: Int
)

data class OrderStatus(
    val id: Int,
    val orderId: Int,
    val newStatus: String
)
data class OrderHistoryResponseDto(
    val data: List<OrderSummaryDto>
)
data class OrderSummaryDto(
    val id: Int,
    val estado: String,
    val fechaCreacion: String,
    val totalItems: Int,
    val totalPrice: Int
)
data class OrderItemDto(
    val id: Int,
    val productoId: Int,
    val productoNombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Int
)

