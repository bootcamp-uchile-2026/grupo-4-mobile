// LaSobremesa
// Define estructura del usuario
//
package com.example.lasobremesa.data.model

import com.google.gson.annotations.SerializedName

data class User (
    val id: Int?,
    val name: String,
    val surname: String,
    val email: String,
    val phone: String,
    val rol: String
)

data class ProfileUser (
    val name: String,
    val surname: String,
    val email: String,
    val phone: String,
    val password: String? = null,
    val okpassword: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponseDto(
    val userId: Int? = null,
    val email: String? = null,
    val nombre: String? = null,
    @SerializedName("access_token") val token: String? = null
)