// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Category
import kotlin.String

// =====================================================================
// 1. DTOs de Red (Reflejan exactamente el JSON de la API / Swagger en español)
// =====================================================================
data class CategoryApiResponse(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null,
    val imagen: String? = null
)
data class CategoryRequestDto(
    val nombre: String
)


// =====================================================================
// 2. Funciones de Mapeo (Traductor de Red [Español] a Dominio [Inglés] y viceversa)
// =====================================================================

/**
 * Traduce el DTO de respuesta de la API (español)
 * al modelo de dominio de tu aplicación (inglés).
 */
fun CategoryApiResponse.toDomain(): Category {
    return Category(
        id = this.id,
        name = this.nombre,
        description = this.descripcion.orEmpty(),
        image = this.imagen.orEmpty()
    )
}

/**
 * Traduce tu modelo de dominio (inglés) hacia un DTO (español)
 * para enviar peticiones POST/PUT a la API.
 */
fun Category.toRequestDto(): CategoryRequestDto {
    return CategoryRequestDto(
        nombre = this.name
    )
}

// Opcional: Extensión útil si la API te devuelve una lista de golpe
fun List<CategoryApiResponse>.toDomainList(): List<Category> {
    return this.map { it.toDomain() }
}
