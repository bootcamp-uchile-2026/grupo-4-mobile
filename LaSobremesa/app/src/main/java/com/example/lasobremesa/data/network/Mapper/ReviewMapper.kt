// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Resena
import kotlin.String

data class ReviewApiResponse(
    val id: Int,
    val clienteId: Int,
    val clienteNombre: String,
    val fechaCreacion: String,
    val productoId: Int,
    val titulo: String,
    val detalle: String,
    val estrellas: Int
)

data class ReviewRequestDto(
    val clienteId: Int,
    val clienteNombre: String,
    val fechaCreacion: String,
    val productoId: Int,
    val titulo: String,
    val detalle: String,
    val estrellas: Int
)

fun ReviewApiResponse.toDomain(): Resena {
    return Resena(
        id = id,
        userId = clienteId,
        clientName = clienteNombre,
        creationDate = fechaCreacion,
        productId = productoId,
        title = titulo,
        detail = detalle,
        stars = estrellas
    )
}

fun List<ReviewApiResponse>.toDomainList(): List<Resena> {
    return map { it.toDomain() }
}

fun Resena.toRequestDto(): ReviewRequestDto {
    return ReviewRequestDto(
        clienteId = this.userId,
        clienteNombre = this.clientName,
        fechaCreacion = this.creationDate,
        productoId = this.productId,
        titulo = this.title,
        detalle = this.detail,
        estrellas = this.stars
    )
}
