package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Subscription

data class SubscriptionResponseDto(
    val id: String? = null,
    val descripcion: String? = null,
    val nombre: String? = null,
    val precio: Int? = null,
    val productosId: List<Int>? = null,
    val activa: Boolean? = null
)

// API -> App
fun SubscriptionResponseDto.toDomain(): Subscription {
    return Subscription(
        id = this.id.orEmpty(),
        description = this.descripcion.orEmpty(),
        planName = this.nombre.orEmpty(),
        price = this.precio ?: 0,
        productsId = this.productosId.orEmpty(),
        enabled = this.activa ?: false
    )
}

// App -> API
fun Subscription.toApiDto(): SubscriptionResponseDto {
    return SubscriptionResponseDto(
        id = this.id,
        descripcion = this.description,
        nombre = this.planName,
        precio = this.price,
        productosId = this.productsId,
        activa = this.enabled
    )
}
