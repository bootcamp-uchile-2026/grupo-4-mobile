package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Producer

// 1. DTO específico de la API para los productores (basado en el JSON de tu Swagger)
data class ProducerApiResponse(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val email: String,
    val telefono: String
)

// 2. Funciones de extensión (Mappers) exclusivas para Producer

// Convierte de la respuesta de la API al modelo de Dominio
fun ProducerApiResponse.toDomain(): Producer {
    return Producer(
        id = this.id,
        name = this.nombre, // Ajusta "name" si en tu modelo de dominio se llama distinto
        description = this.descripcion,
        email = this.email,
        phone = this.telefono
    )
}

// convertir de Dominio model a la API
fun Producer.toApiResponse(): ProducerApiResponse {
    return ProducerApiResponse(
        id = this.id,
        nombre = this.name,
        descripcion = this.description,
        email = this.email,
        telefono = this.phone
    )
}
