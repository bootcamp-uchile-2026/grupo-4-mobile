//LaSobremesa
//vista de datos usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.network.Mapper.UpdateUserRequestDto
import com.example.lasobremesa.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DataUserviewmodel(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun cargarUsuarioPorId(id: Int? = null) {
        viewModelScope.launch {
            try {
                _userState.value = userRepository.obtenerMiPerfil()
                _statusMessage.value = null
            } catch (e: Exception) {
                _statusMessage.value = "Error al cargar usuario: ${e.message}"
            } finally { _isLoading.value = false}
        }
    }

    // actualizar mi perfil
    fun actualizarMiPerfil(
        userId: Int,
        nombre: String,
        apellido: String,
        email: String,
        telefono: String,
        rut: String,
        fechaNacimiento: String,
        password: String
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _statusMessage.value = null
            try {
                val request = UpdateUserRequestDto(
                    nombre = nombre.trim(),
                    apellido = apellido.trim(),
                    telefono = telefono.trim(),
                    rut = rut.trim(),
                    fechaNacimiento = fechaNacimiento.trim()
                )
                val usuarioActualizado = userRepository.actualizarMiPerfil(
                    request = request
                )
                _userState.value = usuarioActualizado
                _statusMessage.value = "Datos actualizados correctamente"
            } catch (e: Exception) {
                _statusMessage.value = "Error al actualizar: ${e.message}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    // crear mi perfil
    fun crearMiPerfil(
        nombre: String,
        apellido: String,
        email: String,
        telefono: String,
        password: String,
        rut: String,
        fechaNacimiento: String,
        confirmarPassword: String
    ) {
        android.util.Log.d("CREAR", "entro crear mi perfil email=$email")
        viewModelScope.launch {
            _isSaving.value = true
            _statusMessage.value = null
            try {
                val perfilCreado = userRepository.crearMiPerfil(
                    nombre = nombre.trim(),
                    apellido = apellido.trim(),
                    email = email.trim(),
                    telefono = telefono.trim(),
                    rut = rut.trim(),
                    fechaNacimiento = fechaNacimiento.trim(),
                    password = password,
                    confirmarPassword = confirmarPassword
                )
                _userState.value = perfilCreado
                _statusMessage.value = "Perfil creado correctamente"
            //otro catch
            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string().orEmpty()
                val detalle = "${e.code()} ${e.message()} $errorBody"
                android.util.Log.e("CREAR retrofit", "HttpException -> $detalle", e)

                _statusMessage.value = when (e.code()) {
                    409 -> when {
                        detalle.contains("rut", ignoreCase = true) ->
                            "El RUT ingresado ya está registrado. Revisa el RUT o inicia sesión."
                        detalle.contains("email", ignoreCase = true) ||
                                detalle.contains("correo", ignoreCase = true) ->
                            "El email ingresado ya está registrado. Usa otro email o inicia sesión."
                        else ->
                            "El usuario ya existe. Verifica el email o el RUT."
                    }
                    400 -> "Datos no válidos. Revisa email, RUT, teléfono y fecha de nacimiento."
                    401 -> "No autenticado. Inicia sesión nuevamente para continuar."
                    403 -> "Acceso denegado. No tienes permisos para realizar esta acción."
                    else -> "Error HTTP ${e.code()}. ${errorBody.ifBlank { "Intenta nuevamente." }}"
                }
            } catch (e: Exception) {
                val detalle = e.message.orEmpty()
                android.util.Log.e("CREAR", "exception -> ${e::class.simpleName}: $detalle", e)
                val esConflicto409 = detalle.contains("409", ignoreCase = true) ||
                        detalle.contains("Conflict", ignoreCase = true) ||
                        detalle.contains("conflicto", ignoreCase = true)
                val esBadRequest400 = detalle.contains("400", ignoreCase = true) ||
                        detalle.contains("Bad Request", ignoreCase = true)
                val esNoAutenticado401 = detalle.contains("401", ignoreCase = true) ||
                        detalle.contains("Unauthorized", ignoreCase = true)
                val esAccesoNegado403 = detalle.contains("403", ignoreCase = true) ||
                        detalle.contains("Forbidden", ignoreCase = true)

                _statusMessage.value = when {
                    esConflicto409 && detalle.contains("rut", ignoreCase = true) ->
                        "El RUT ingresado ya está registrado. Revisa el RUT o inicia sesión."

                    esConflicto409 && (detalle.contains(
                        "email",
                        ignoreCase = true
                    ) || detalle.contains("correo", ignoreCase = true)) ->
                        "El email ingresado ya está registrado. Usa otro email o inicia sesión."

                    esConflicto409 ->
                        "El usuario ya existe. Verifica el email o el RUT."

                    esBadRequest400 ->
                        "Datos no válidos. Revisa email, RUT, teléfono y fecha de nacimiento."

                    esNoAutenticado401 ->
                        "No autenticado. Inicia sesión nuevamente para continuar."

                    esAccesoNegado403 ->
                        "Acceso negado. No tienes permisos para realizar esta acción."

                    else ->
                        "No se pudo crear el perfil. Intenta nuevamente."
                }
            } finally {
                _isSaving.value = false
            }
        }
    }
}