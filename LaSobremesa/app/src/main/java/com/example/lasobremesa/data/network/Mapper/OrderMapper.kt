package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.Order_Item

// 1. DTOs de Red (coinciden con el JSON de Swagger)
data class OrderResponseDto(
    val id: Int,
    val usuarioId: Int,
    val items: List<OrderItemResponseDto>,
    val totalItems: Int,
    val totalPrice: Int,
    val estado: String,
    val fechaCreacion: String
)

data class OrderItemResponseDto(
    val productoId: Int,
    val productoNombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Int
)

// 2. Funciones de mapeo hacia los modelos de la app
fun OrderResponseDto.toOrder(): Order {
    return Order(
        id = this.id,
        usuarioId = this.usuarioId,
        items = this.items.map { it.toOrderItem() },
        totalItems = this.totalItems,
        totalPrice = this.totalPrice,
        estado = this.estado,
        date = this.fechaCreacion
    )
}

fun OrderItemResponseDto.toOrderItem(): Order_Item {
    return Order_Item(
        productoId = this.productoId,
        productName = this.productoNombre,
        priceUnit = this.precioUnitario,
        cantidad = this.cantidad,
        subtotal = this.subtotal
    )
}

// 3. Mapeo inverso (por si necesitas enviar un Order hacia la API)
fun Order.toDto(): OrderResponseDto {
    return OrderResponseDto(
        id = this.id,
        usuarioId = this.usuarioId,
        items = this.items.map { it.toDto() },
        totalItems = this.totalItems,
        totalPrice = this.totalPrice,
        estado = this.estado,
        fechaCreacion = this.date
    )
}

fun Order_Item.toDto(): OrderItemResponseDto {
    return OrderItemResponseDto(
        productoId = this.productoId,
        productoNombre = this.productName,
        precioUnitario = this.priceUnit,
        cantidad = this.cantidad,
        subtotal = this.subtotal
    )
}