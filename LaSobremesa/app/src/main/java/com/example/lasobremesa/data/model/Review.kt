// LaSobremesa
// Define estructura de reseña del productos, del cliente
//
package com.example.lasobremesa.data.model

data class Resena(
    val id: Int,
    val clienteId: Int,
    val productoId:Int,
    val titulo: String,
    val detalle: String,
    val estrellas: Int
)