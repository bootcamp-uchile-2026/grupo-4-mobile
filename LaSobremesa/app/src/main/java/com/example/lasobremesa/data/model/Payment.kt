// LaSobremesa
// Define estructura de pago usuario
//
package com.example.lasobremesa.data.model

data class Payment(
    val id: Int,
    val alias: String,
    val brand: String,
    val lastFour: String,
    val expMonth: Int,
    val expYear: Int,
    val titular: String,
    val default: Boolean,
    val expired: Boolean
)
