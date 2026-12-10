// LaSobremesa
// susbscripcion  NO DEFINIDA EN MODELO DATOS  YO LA CREE
//
package com.example.lasobremesa.data.model

data class Subscription(
    val id: String,
    val description: String,
    val planName: String,
    val price: Int,
    val productsId: List<Int> = emptyList(),
    val enabled: Boolean
)


