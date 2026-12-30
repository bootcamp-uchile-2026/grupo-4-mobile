// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Carrito
import com.example.lasobremesa.data.model.Cart_Item

data class CartResponseDto(
    val cartId: Int? = null,
    val userId: Int? = null,
    val items: List<CartItemResponseDto>? = null,
    val totalItems: Int? = null,
    val totalPrice: Int? = null
)

// Backend lo devuelve y pueden venir nulos
data class CartItemResponseDto(
    val itemId: Int? = null,
    val itemName: String? = null,
    val unitPrice: Int? = null,
    val cantidad: Int? = null, //ex quantity de API
    val subtotal: Int? = null,
    val stockDisponible: Int? = null,
    val disponible: Boolean
)

data class AddCartItemRequest(
    val itemId: Int,
    val cantidad: Int
)

/**
 * Transforma el DTO de cada ítem al modelo Cart_Item.
 */
fun CartItemResponseDto.toDomain(): Cart_Item {
    val safeQuantity = this.cantidad ?: 1
    val safeUnitPrice = this.unitPrice ?: 0
    return Cart_Item(
        itemId = this.itemId ?: 0,
        itemName = this.itemName ?: "Producto",
        unitPrice = safeUnitPrice,
        cantidad = safeQuantity,
        subtotal = this.subtotal ?: (safeUnitPrice * safeQuantity),
        stockDisponible = this.stockDisponible,
        disponible = this.disponible
    )
}

/**
 * Transforma el DTO de respuesta del carrito al modelo de datos de la app.
 */
fun CartResponseDto.toDomain(): Carrito {
    val domainItems: List<Cart_Item> = this.items.orEmpty().map { dto ->
        dto.toDomain()
    }
    return Carrito(
        id = this.cartId ?: 0,
        userId = this.userId ?: 0,
        items = domainItems,
        totalItems = this.totalItems ?: domainItems.sumOf { item -> item.cantidad },
        totalprice = this.totalPrice ?: domainItems.sumOf { item -> item.subtotal }
    )
}
