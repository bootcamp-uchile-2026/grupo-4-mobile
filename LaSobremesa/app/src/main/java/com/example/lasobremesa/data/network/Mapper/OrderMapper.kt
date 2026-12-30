// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.OrderHistoryResponseDto
import com.example.lasobremesa.data.model.OrderItemDto
import com.example.lasobremesa.data.model.OrderSummaryDto
import com.example.lasobremesa.data.model.Order_Item

fun OrderItemDto.toDomain(): Order_Item = Order_Item(
    id = id,
    productId = productoId,
    productName = productoNombre,
    priceUnit = precioUnitario,
    quantity = cantidad,
    subtotal = subtotal
)

fun List<OrderItemDto>.toOrderItems(): List<Order_Item> = map { it.toDomain() }

fun OrderSummaryDto.toOrder(userId: Int = 0): Order = Order(
    id = id,
    userId = userId,
    items = emptyList(),
    totalItems = totalItems,
    totalPrice = totalPrice,
    status = estado,
    date = fechaCreacion
)

fun OrderHistoryResponseDto.toOrders(userId: Int = 0): List<Order> =
    data.map { it.toOrder(userId = userId) }
