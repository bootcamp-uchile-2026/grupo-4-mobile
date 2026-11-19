package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Payment

// ============================================================================
// 1. DTOs de Red (Reflejan exactamente el JSON de la API / Swagger en español)
// ============================================================================

data class Metodos_pagos(

    val id: Int,
    val alias: String,
    val marca: String,
    val ultimosCuatro: String,
    val mesExpiracion: Int,
    val anioExpiracion: Int,
    val titular: String,
    val esPredeterminado: Boolean,
    val vencida: Boolean
)

data class PaymentRequestDto(
    val alias: String,
    val marca: String,
    val ultimosCuatro: String,
    val mesExpiracion: Int,
    val anioExpiracion: Int,
    val titular: String,
    val esPredeterminado: Boolean
)

// ============================================================================
// 2. Funciones de Mapeo (Traducción de Red [Español] a Dominio [Inglés])
// ============================================================================

/**
 * Traduce el DTO de respuesta de la API (español)
 * al modelo de dominio de tu aplicación (inglés).
 */
fun Metodos_pagos.toDomain(): Payment {

    return Payment(
        id = this.id,
        alias = this.alias,
        brand = this.marca,
        lastFour = this.ultimosCuatro,
        expMonth = this.mesExpiracion,
        expYear = this.anioExpiracion,
        titular = this.titular,
        default = this.esPredeterminado,
        expired = this.vencida
    )
}

// ============================================================================
// 3. Funciones de Mapeo Inverso (Dominio [Inglés] a DTO [Español])
// ============================================================================

/**
 * Traduce tu modelo de dominio (inglés) hacia un DTO (español)
 * para enviar peticiones POST/PUT a la API.
 */
fun Payment.toRequestDto(): PaymentRequestDto {
    return PaymentRequestDto(
        alias = this.alias,
        marca = this.brand,
        ultimosCuatro = this.lastFour,
        mesExpiracion = this.expMonth,
        anioExpiracion = this.expYear,
        titular = this.titular,
        esPredeterminado = this.default
    )
}