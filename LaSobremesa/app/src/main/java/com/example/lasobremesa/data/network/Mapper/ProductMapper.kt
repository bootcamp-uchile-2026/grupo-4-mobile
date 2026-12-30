// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.model.ProductImage
import com.example.lasobremesa.data.model.SensoryProfile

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
    val stock: Int,
    val disponible: Boolean,
    val imagenes: List<ProductImageApiResponse> = emptyList(),
    val tipoConservacion: String,
    val valoracion: Double,
    val cantidadResenas: Int,
    val destacado: Boolean,
    // Campos agregados en Swagger (español)
    val lote: String? = null,
    val fechaElaboracion: String? = null,
    val nota: String? = null,
    val formato: String? = null,
    val perfilSensorial: List<SensoryProfileApiResponse> = emptyList(),
    val acompanamientos: List<String> = emptyList(),
    val unidadesVendidas: Int = 0
)

data class SensoryProfileApiResponse(
    val nombre: String = "",
    val nivel: Int = 0,
    val texto: String = ""
)

data class ProductImageApiResponse(
    val id: Int,
    val ruta: String,
    val esPrincipal: Boolean
)

data class PaginatedProductsApiResponse(
    val productos: List<ProductApiResponse> = emptyList(),
    val total: Int = 0
)

// 2. Convierte de API (español) a modelo de dominio (inglés / mezcla actual)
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
        stock = this.stock,
        available = this.disponible,
        images = this.imagenes.map { imgDto ->
            ProductImage(
                id = imgDto.id,
                ruta = imgDto.ruta,
                esPrincipal = imgDto.esPrincipal
            )
        },
        tipoConservacion = this.tipoConservacion,
        valoration = this.valoracion,
        reviewNumbers = this.cantidadResenas,
        feature = this.destacado,
        batch = this.lote,
        productionDate = this.fechaElaboracion,
        note = this.nota,
        format = this.formato,
        sensoryProfile = this.perfilSensorial.map { profileDto ->
            SensoryProfile(
                name = profileDto.nombre,
                level = profileDto.nivel,
                text = profileDto.texto
            )
        },
        pairings = this.acompanamientos,
        unitsSold = this.unidadesVendidas
    )
}

// 3. Convierte de modelo de dominio a API (español)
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
        stock = this.stock,
        disponible = this.available,
        imagenes = this.images.map { imgDomain ->
            ProductImageApiResponse(
                id = imgDomain.id,
                ruta = imgDomain.ruta,
                esPrincipal = imgDomain.esPrincipal
            )
        },
        tipoConservacion = this.tipoConservacion,
        valoracion = this.valoration,
        cantidadResenas = this.reviewNumbers,
        destacado = this.feature,
        lote = this.batch,
        fechaElaboracion = this.productionDate,
        nota = this.note,
        formato = this.format,
        perfilSensorial = this.sensoryProfile.map { profileDomain ->
            SensoryProfileApiResponse(
                nombre = profileDomain.name,
                nivel = profileDomain.level,
                texto = profileDomain.text
            )
        },
        acompanamientos = this.pairings,
        unidadesVendidas = this.unitsSold
    )
}
