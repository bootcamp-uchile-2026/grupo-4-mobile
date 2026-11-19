// LaSobremesa
// Define estructura del usuario
//
package com.example.lasobremesa.data.model

data class User (
    val id: Int?,
    val name: String,
    val surname: String,
    val email: String,
    val phone: String,
    val rut: String?,
    val rol: String, //agregado
    val password: String? = null // agregado
)
