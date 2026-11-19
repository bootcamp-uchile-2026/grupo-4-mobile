// LaSobremesa
// Define estructura de stock de producto
//
package com.example.lasobremesa.data.model

data class Stock(
    val id: Int,
    val productoId: Int,
    val cantidad: Int,
    val stockMinimo: Int
)