package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Datos_despacho

// =========================================================================
// 1. DTOs de Red (Reflejan exactamente el JSON de la API / Swagger en español)
// =========================================================================

data class AddressApiResponse(
    val id: Int,
    val usuarioId: Int?, // Campo que agregarás en el backend
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val region: String
)

data class AddressRequestDto(
    val usuarioId: Int,
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val region: String
)

// =========================================================================
// 2. Funciones de Mapeo (Traducción de Red [Español] a Dominio [Inglés] y viceversa)
// =========================================================================

/**
 * Traduce el DTO de respuesta de la API (español)
 * al modelo de dominio de tu aplicación (inglés).
 */
fun AddressApiResponse.toDomain(): Datos_despacho {
    return Datos_despacho(
        id = this.id,
        usuarioId = this.usuarioId ?: 0,
        street = this.calle,
        number = this.numero,
        commune = this.comuna,
        city = this.ciudad,
        region = this.region
    )
}

/**
 * Traduce tu modelo de dominio (inglés) hacia un DTO (español)
 * para enviar peticiones POST/PUT a la API.
 */
fun Datos_despacho.toRequestDto(): AddressRequestDto {
    return AddressRequestDto(
        usuarioId = this.usuarioId,
        calle = this.street,
        numero = this.number,
        comuna = this.commune,
        ciudad = this.city,
        region = this.region
    )
}
