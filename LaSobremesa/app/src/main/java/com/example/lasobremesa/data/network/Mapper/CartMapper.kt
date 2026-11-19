package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Carrito
import com.example.lasobremesa.data.model.Cart_Item

data class CartResponseDto(
    val cartId: Int,
    val userId: Int,
    val items: List<CartItemResponseDto>,
    val totalItems: Int,
    val totalPrice: Int
)
data class CartItemResponseDto(
    val itemId: Int,
    val itemName: String,
    val unitPrice: Int,
    val quantity: Int,
    val subtotal: Int
)
/**
 * Transforma el DTO de respuesta del carrito al modelo de datos de la app.
 */
fun CartResponseDto.toDomain(): Carrito {
    return Carrito(
        id = this.cartId,
        userId = this.userId,
        items = this.items.map { it.toDomain() },
        totalItems = this.totalItems,
        totalprice = this.totalPrice
    )
}

/**
 * Transforma el DTO de cada ítem al modelo Cart_Item.
 * (Nota: Si en el futuro necesitas usar el `unitPrice`, puedes agregarlo también a tu data class Cart_Item).
 */
fun CartItemResponseDto.toDomain(): Cart_Item {
    return Cart_Item(
        itemId = this.itemId,
        itemName = this.itemName,
        unitPrice = this.unitPrice,
        quantity = this.quantity,
        subtotal = this.subtotal
    )
}
