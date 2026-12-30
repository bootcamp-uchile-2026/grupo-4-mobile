// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.model.ProfileUser
import com.google.gson.annotations.SerializedName
import kotlin.Int
import kotlin.String

// ==========================================
// 1. DTOs de Red (API / Swagger)
// ==========================================

data class UserApiResponse(
    val id: Int?,
    val nombre: String?,
    val apellido: String?,
    val email: String?,
    val telefono: String?,
    val rut: String,
    val fechaNacimiento: String,
    val rol: String?,
    val proveedorId: Int? = null,
    val imagen: String? = null
)

data class RegisterUserRequestDto(
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String,
    val rut: String,
    val fechaNacimiento: String,
    val password: String,
    @SerializedName("confirmarPassword")
    val okPassword: String
)
data class CreateUserRequestDto(
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String,
    val rut: String,
    val fechaNacimiento: String,
    val password: String,
    val confirmarPassword: String,
    val proveedorId: Int? = null,
    val imagen: String? = null
)

data class UpdateUserRequestDto(
    val nombre: String? = null,
    val apellido: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val rut: String? = null,
    val fechaNacimiento: String? = null,
    val password: String? = null
)

// ==========================================
// 2. Funciones de Mapeo
// ==========================================

/**
 * Para GET /usuarios y GET /usuarios/{id}
 */
fun UserApiResponse.toDomain(): User {
    return User(
        id = this.id,
        name = this.nombre.orEmpty(),
        surname = this.apellido.orEmpty(),
        email = this.email.orEmpty(),
        phone = this.telefono.orEmpty(),
        rut = this.rut.orEmpty(),
        birthdate = this.fechaNacimiento.orEmpty(),
        rol = this.rol.orEmpty()
    )
}

fun List<UserApiResponse>.toDomainList(): List<User> {
    return this.map { it.toDomain() }
}
/**
 * Para POST /usuarios (crear usuario desde ProfileUser)
 */
fun ProfileUser.toRegisterUserRequestDto(
    fallbackPassword: String = ""
): RegisterUserRequestDto {
    val resolvedPassword = this.password
        ?.takeIf { it.isNotBlank() }
        ?: fallbackPassword
    val resolvedOkPassword = this.okpassword
        ?.takeIf { it.isNotBlank() }
        ?: resolvedPassword
    return RegisterUserRequestDto(
        nombre = this.name.trim(),
        apellido = this.surname.trim(),
        email = this.email.trim(),
        telefono = this.phone.trim(),
        rut = this.rut.trim(),
        fechaNacimiento = this.birthdate.trim(),
        password = resolvedPassword,
        okPassword = resolvedOkPassword
    )
}

/**
 * Para PATCH /usuarios/{id}
 */
fun ProfileUser.toUpdateUserRequestDto(
    overridePassword: String? = null
): UpdateUserRequestDto {
    val finalPassword = overridePassword?.takeIf { it.isNotBlank() }
        ?: this.password?.takeIf { it.isNotBlank() }
    return UpdateUserRequestDto(
        nombre = this.name,
        apellido = this.surname,
        email = this.email,
        telefono = this.phone,
        rut = this.rut.trim().uppercase(),
        fechaNacimiento = this.birthdate.trim()
    )
}
/**
 * Convierte respuesta de GET / API a ProfileUser (sin contraseña)
 */
fun UserApiResponse.toProfileUser(
    password: String? = null
): ProfileUser {
    return ProfileUser(
        name = this.nombre.orEmpty(),
        surname = this.apellido.orEmpty(),
        email = this.email.orEmpty(),
        phone = this.telefono.orEmpty(),
        rut = this.rut.orEmpty(),
        birthdate = this.fechaNacimiento.orEmpty(),
        password = password,
        okpassword = password,
        proveedorId = this.proveedorId,
        imagen = this.imagen
    )
}

