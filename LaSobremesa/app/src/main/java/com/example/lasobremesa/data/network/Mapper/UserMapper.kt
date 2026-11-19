package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.User

// ============================================================================
// 1. DTOs de Red (Lo que viene de la API / Swagger - En español)
// ============================================================================

data class UserApiResponse(
    val id: Int?,
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String,
    val rut: String?,          // Incluido para calzar con el Wireframe ("Mis datos")
    val rol: String
)

data class RegisterRequestDto(
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String,
    val password: String,      // Necesario para el registro en la BD / Swagger
    val rol: String
)

// ============================================================================
// 2. Funciones de Mapeo (Traducción de Red a Dominio y viceversa)
// ============================================================================

/**
 * Traduce el DTO de respuesta de la API (español)
 * al modelo de dominio de tu aplicación (User - inglés).
 */
fun UserApiResponse.toDomain(): User {
    return User(
        id = this.id,
        name = this.nombre,         // nombre -> name
        surname = this.apellido,    // apellido -> surname
        email = this.email,
        phone = this.telefono,      // telefono -> phone
        rut = this.rut,             // rut unificado del wireframe
        rol = this.rol,             // rol
        password = null             // Seguridad: la contraseña nunca se expone en la lectura del perfil
    )
}

/**
 * Traduce el modelo de la app (User) al DTO de petición
 * para cuando necesites registrar un usuario nuevo en la API (POST).
 */
fun User.toRegisterRequestDto(): RegisterRequestDto {
    return RegisterRequestDto(
        nombre = this.name,
        apellido = this.surname,
        email = this.email,
        telefono = this.phone,
        password = this.password.orEmpty(),
        rol = this.rol
    )
}
