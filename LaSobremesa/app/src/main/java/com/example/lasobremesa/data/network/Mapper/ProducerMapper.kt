// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.model.images_Item
import kotlin.String

// 1. DTO específico de la API para los productores (basado en el JSON de tu Swagger)
data class ProducerApiResponse(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val email: String,
    val telefono: String,
    val origen: String,
    val comuna: String,
    val region: String,
    val imagenes: List<ImageApiResponse> = emptyList()
)

data class ImageApiResponse(
    val id: Int,
    val ruta: String,
    val esPrincipal: Boolean
)

// 2. Funciones de extensión (Mappers) exclusivas para Producer

// Convierte de la respuesta de la API al modelo de Dominio
fun ProducerApiResponse.toDomain(): Producer {
    return Producer(
        id = this.id,
        name = this.nombre,
        description = this.descripcion,
        email = this.email,
        phone = this.telefono,
        origin = this.origen.orEmpty(),
        commune = this.comuna.orEmpty(),
        region = this.region.orEmpty(),
        images = this.imagenes.map {it.toDomain() }
    )
}
fun ImageApiResponse.toDomain(): images_Item {
    return images_Item(
        id = this.id,
        route = this.ruta,
        isMain = this.esPrincipal
    )
}

// convertir de Dominio model a la API
fun Producer.toApiResponse(): ProducerApiResponse {
    return ProducerApiResponse(
        id = this.id,
        nombre = this.name,
        descripcion = this.description,
        email = this.email,
        telefono = this.phone,
        origen = this.origin,
        comuna = this.commune,
        region = this.region,
        imagenes = this.images.map { it.toApiResponse()}
    )
}

fun images_Item.toApiResponse(): ImageApiResponse {
    return ImageApiResponse(
        id = this.id,
        ruta = this.route,
        esPrincipal = this.isMain
    )
}
