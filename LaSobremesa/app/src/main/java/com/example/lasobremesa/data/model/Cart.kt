// LaSobremesa
// Define estructura deñ carrito
//
package com.example.lasobremesa.data.model


data class Carrito(
    val id: Int,
    val userId: Int,
    val items: List<Cart_Item>,
    val totalItems: Int,
    val totalprice: Int
)
data class Cart_Item(
    val itemId: Int,
    val itemName : String,
    val unitPrice : Int,
    val cantidad : Int,
    val subtotal : Int,
    val stockDisponible : Int?,
    val disponible : Boolean
)
