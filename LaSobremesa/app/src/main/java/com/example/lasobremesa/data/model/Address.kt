// LaSobremesa
// Define estructura de direccion despacho
//
package com.example.lasobremesa.data.model

data class Address(
    val id: Int,
    val street: String,
    val number: String,
    val commune: String,
    val city: String,
    val region: String,
    val esPredeterminado: Boolean,
    val apartment: String? = null,
    val alias: String? = null,
    val recipientName: String? = null,
    val phone: String? = null,
    val instructions: String? = null
)
