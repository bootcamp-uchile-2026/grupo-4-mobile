package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.Order_Item

// 1. DTOs de Red (Lo que viene de la API - Español / Estilo API)
// ==========================================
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

// ==========================================
// 2. Entidades de Base de Datos / Dominio (En inglés, como tu BD)
// ==========================================
data class OrderEntity(
    val id: Int,
    val userId: Int,
    val items: List<OrderItemEntity>,
    val totalItems: Int,
    val totalPrice: Int,
    val status: String,
    val createdAt: String
)

data class OrderItemEntity(
    val productId: Int,
    val productName: String,
    val unitPrice: Int,
    val quantity: Int,
    val subtotal: Int
)

// ==========================================
// 3. Extensiones Mapper (Las funciones que hacen la traducción)
// ==========================================

// Traduce de DTO (API) a Entidad (Base de datos)
fun OrderResponseDto.toEntity(): OrderEntity {
    return OrderEntity(
        id = this.id,
        userId = this.usuarioId,          // usuarioId -> userId
        items = this.items.map { it.toEntity() }, // Mapea la lista de items también
        totalItems = this.totalItems,
        totalPrice = this.totalPrice,
        status = this.estado,             // estado -> status
        createdAt = this.fechaCreacion    // fechaCreacion -> createdAt
    )
}

fun OrderItemResponseDto.toEntity(): OrderItemEntity {
    return OrderItemEntity(
        productId = this.productoId,      // productoId -> productId
        productName = this.productoNombre,  // productoNombre -> productName
        unitPrice = this.precioUnitario,  // precioUnitario -> unitPrice
        quantity = this.cantidad,         // cantidad -> quantity
        subtotal = this.subtotal
    )
}

// (Opcional) Si también necesitas traducir de BD hacia la API:
fun OrderEntity.toDto(): OrderResponseDto {
    return OrderResponseDto(
        id = this.id,
        usuarioId = this.userId,
        items = this.items.map { it.toDto() },
        totalItems = this.totalItems,
        totalPrice = this.totalPrice,
        estado = this.status,
        fechaCreacion = this.createdAt
    )
}

fun OrderItemEntity.toDto(): OrderItemResponseDto {
    return OrderItemResponseDto(
        productoId = this.productId,
        productoNombre = this.productName,
        precioUnitario = this.unitPrice,
        cantidad = this.quantity,
        subtotal = this.subtotal
    )
}
