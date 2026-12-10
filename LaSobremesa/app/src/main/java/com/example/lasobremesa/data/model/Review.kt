// LaSobremesa
// Define estructura de reseña del productos, del cliente
//
package com.example.lasobremesa.data.model

data class Resena(
    val id: Int,
    val userId: Int,
    val productId:Int,
    val title: String,
    val detail: String,
    val stars: Int
)