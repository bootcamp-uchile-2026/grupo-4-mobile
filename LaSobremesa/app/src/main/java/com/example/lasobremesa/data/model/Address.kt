// LaSobremesa
// Define estructura de direccion despacho
//
package com.example.lasobremesa.data.model

data class Datos_despacho(
    val id: Int,
    val usuarioId: Int, // agregado
    val street: String,
    val number: String,
    val commune: String,
    val city: String,
    val region: String
)
