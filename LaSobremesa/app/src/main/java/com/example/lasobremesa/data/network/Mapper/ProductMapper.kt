package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.model.ProductImage
import com.google.gson.annotations.SerializedName

// 1. DTO específico de la API para los productos
data class ProductApiResponse(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val ingredientes: String,
    val valorNutricional: String,
    val categoriaId: Int,
    val proveedorId: Int,
    val precio: Int,
    val fechaVencimiento: String,
    val descuento: Int,
    val precioDescuento: Double,
    val imagenes: List<ProductImageApiResponse>,
    val tipoConservacion: String,
    val valoracion: Double,
    val favorito: Boolean
)
data class ProductImageApiResponse(
    val id: Int,
    val ruta: String,
    val esPrincipal: Boolean
)

// 2. convierte de API a model
fun ProductApiResponse.toDomain(): Product {
    return Product(
        id = this.id,
        name = this.nombre,
        description = this.descripcion,
        ingredients = this.ingredientes,
        valorNutricional = this.valorNutricional,
        categoriaId = this.categoriaId,
        producerId = this.proveedorId,
        price = this.precio,
        fechaVencimiento = this.fechaVencimiento,
        descuento = this.descuento,
        precioDescuento = this.precioDescuento,
        images = this.imagenes.map{imgDto ->
            ProductImage(
                id = imgDto.id,
                ruta = imgDto.ruta,
                esPrincipal = imgDto.esPrincipal
            )
        },
        tipoConservacion = this.tipoConservacion,
        valoracion = this.valoracion,
        favorito = this.favorito
    )
}
// convierte de model a API
fun Product.toApiResponse(): ProductApiResponse {
    return ProductApiResponse(
        id = this.id,
        nombre = this.name,
        descripcion = this.description,
        ingredientes = this.ingredients,
        valorNutricional = this.valorNutricional,
        categoriaId = this.categoriaId,
        proveedorId = this.producerId,
        precio = this.price,
        fechaVencimiento = this.fechaVencimiento,
        descuento = this.descuento,
        precioDescuento = this.precioDescuento,
        imagenes = this.images.map{ imgDomain ->
            ProductImageApiResponse(
                id = imgDomain.id,
                ruta = imgDomain.ruta,
                esPrincipal = imgDomain.esPrincipal
            )
        },
        tipoConservacion = this.tipoConservacion,
        valoracion = this.valoracion,
        favorito = this.favorito
    )
}
