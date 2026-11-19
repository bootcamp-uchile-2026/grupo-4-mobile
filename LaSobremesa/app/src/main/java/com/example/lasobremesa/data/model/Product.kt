// LaSobremesa
// Define estructura deñ producto
//
package com.example.lasobremesa.data.model

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val ingredients: String,
    val valorNutricional: String,
    val categoriaId: Int,
    val producerId: Int,
    val price: Int,
    val fechaVencimiento: String,
    val descuento: Int,
    val precioDescuento: Double,
    val images: List<ProductImage>,
   val tipoConservacion: String,
    val valoracion: Double,
    val favorito: Boolean
){
    val fullImageUrl: String
        get() = "http://13.184.190.150:3000${images.firstOrNull()?.ruta ?: ""}"
}
data class ProductImage(
    val id: Int,
    val ruta: String,
    val esPrincipal: Boolean
)