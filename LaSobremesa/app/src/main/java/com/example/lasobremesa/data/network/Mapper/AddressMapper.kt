// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Address
import kotlin.String

// =========================================================================
// 1. DTOs de Red (Reflejan exactamente el JSON de la API / Swagger en español)
// =========================================================================

data class AddressApiResponse(
    val id: Int,
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val region: String,
    val esPredeterminado: Boolean,
    val depto: String? = null,
    val alias: String,
    val nombreReceptor: String,
    val telefono: String,
    val instrucciones: String? = null
)

data class AddressRequestDto(
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val region: String,
    val esPredeterminado: Boolean,
    val depto: String? = null,
    val alias: String,
    val nombreReceptor: String,
    val telefono: String,
    val instrucciones: String? = null
)

// =========================================================================
// 2. Funciones de Mapeo (Traducción de Red [Español] a Dominio [Inglés] y viceversa)
// =========================================================================

/**
 * Traduce el DTO de respuesta de la API (español)
 * al modelo de dominio de tu aplicación (inglés).
 */
fun AddressApiResponse.toDomain(): Address {
    return Address(
        id = this.id,
        street = this.calle,
        number = this.numero,
        commune = this.comuna,
        city = this.ciudad,
        region = this.region,
        esPredeterminado = this.esPredeterminado,
        apartment = this.depto,
        alias = this.alias,
        recipientName = this.nombreReceptor,
        phone = this.telefono,
        instructions = this.instrucciones)
}

fun Address.toRequestDto(): AddressRequestDto {
    return AddressRequestDto(
        calle = this.street,
        numero = this.number,
        comuna = this.commune,
        ciudad = this.city,
        region = this.region,
        esPredeterminado = this.esPredeterminado,
        depto = this.apartment,
        alias = this.alias.orEmpty(),
        nombreReceptor = this.recipientName.orEmpty(),
        telefono = this.phone.orEmpty(),
        instrucciones = this.instructions
    )
}
