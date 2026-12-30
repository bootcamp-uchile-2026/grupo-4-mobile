// LaSobremesa
// Define estructura del producto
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
    val stock: Int,
    val available: Boolean,
    val images: List<ProductImage>,
    val tipoConservacion: String,
    val valoration: Double,
    val reviewNumbers: Int,
    val feature : Boolean, // ex favorito se llama ahora
    val batch: String? = null,
    val productionDate: String? = null,
    val note: String? = null,
    val format: String? = null,
    val sensoryProfile: List<SensoryProfile> = emptyList(),
    val pairings: List<String> = emptyList(),
    val unitsSold: Int = 0
) {
    val fullImageUrl: String
        get() {
            val ruta = images.firstOrNull { it.esPrincipal }?.ruta
                ?: images.firstOrNull()?.ruta
                ?: return ""
            return "https://13-184-190-150.sslip.io$ruta"
        }
}
    data class ProductImage(
        val id: Int,
        val ruta: String,
        val esPrincipal: Boolean
    )
    data class SensoryProfile(
       val name: String = "",
       val level: Int = 0,
       val text: String = ""
   )

