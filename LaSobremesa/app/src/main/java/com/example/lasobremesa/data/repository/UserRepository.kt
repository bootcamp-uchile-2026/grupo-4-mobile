package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.LoginRequest
import com.example.lasobremesa.data.model.LoginResponseDto
import com.example.lasobremesa.data.model.ProfileUser
import com.example.lasobremesa.data.network.Mapper.UpdateUserRequestDto
import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.CreateUserRequestDto
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.Mapper.toRegisterUserRequestDto
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.data.session.UserSessionManager
import kotlin.Int
import kotlin.String

class UserRepository(
    private val apiService: LaSobremesaApiService,
    private val sessionManager: UserSessionManager = SessionProvider.userSessionManager
) {
    fun userIdFlow() = sessionManager.userId

    // Obtiene la lista completa de usuarios y mapea cada uno al modelo de dominio (User)
    suspend fun obtenerUsuarios(): List<User> {
        val responseList = apiService.obtenerUsuarios()
        return responseList.map { it.toDomain() }
    }

    /**
     * Obtiene un usuario específico por su ID y lo mapea al modelo de dominio (User).
     */
    suspend fun obtenerUsuarioPorId(id: Int? = sessionManager.currentUserId): User {
        val targetId = requireNotNull(id) { "no hay usuario disponible" }
        val response = apiService.obtenerUsuariosPorId(id = targetId)
        return response.toDomain()
    }

    // Obtiene perfil usuario
    suspend fun obtenerMiPerfil(): User {
        val response = apiService.obtenerMiPerfil()
        return response.toDomain()
    }

    suspend fun registrarUsuario(
        profileUser: ProfileUser,
        fallbackPassword: String = ""
    ): Result<User> {
        return try {
            val requestDto = profileUser.toRegisterUserRequestDto(
                fallbackPassword = fallbackPassword
            )
            val response = apiService.registrarUsuario(request = requestDto)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Login y guardado de sesión
    suspend fun login(email: String, password: String): Result<LoginResponseDto> {
        return try {
            val response = apiService.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )

            if (!response.isSuccessful) {
                val errorDetail = response.errorBody()?.string()
                return Result.failure(Exception(errorDetail?.ifBlank { null }
                    ?: "Error ${response.code()}:email o contraseña incorrectos")
                )
            }

            val body = response.body()
                ?: return Result.failure(Exception("Respuesta vacía del servidor"))
            // paso 1
            val resolvedToken = body.token
            val resolvedEmail = body.email?.ifBlank { null } ?: email
            sessionManager.saveSession(
                userId = body.userId,
                token = resolvedToken,
                email = resolvedEmail
            )
            // paso 2
            if (!resolvedToken.isNullOrBlank()) {
                try {
                    val profile = apiService.obtenerMiPerfil()
                    sessionManager.saveSession(
                        userId = profile.id ?: body.userId,
                        token = resolvedToken,
                        email = profile.email?.ifBlank {null} ?: resolvedEmail
                    )
                } catch (_: Exception) {
                    // Si falla la consulta de perfil, conservamos al menos el token y el email
                }
            }
            Result.success(body)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarMiPerfil(request: UpdateUserRequestDto): User {
        val response = apiService.actualizarMiPerfil(request = request)
        return response.toDomain()
    }
    suspend fun crearMiPerfil(
        nombre: String,
        apellido: String,
        email: String,
        telefono: String,
        rut: String,
        fechaNacimiento: String,
        password: String,
        confirmarPassword: String = password
    ): User {
        val request = CreateUserRequestDto(
            nombre = nombre.trim(),
            apellido = apellido.trim(),
            email = email.trim(),
            telefono = telefono.trim(),
            rut = rut.trim(),
            fechaNacimiento = fechaNacimiento.trim(),
            password = password,
            confirmarPassword = confirmarPassword
        )
        val response = apiService.crearMiPerfil(request = request)
        return response.toDomain()
    }
}
