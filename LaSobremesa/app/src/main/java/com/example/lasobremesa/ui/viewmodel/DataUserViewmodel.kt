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

class DataUserViewmodel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun cargarUsuarioPorId(id: Int) {
        viewModelScope.launch {
            try {
                _userState.value = userRepository.obtenerUsuarioPorId(id)
                _statusMessage.value = null
            } catch (e: Exception) {
                _statusMessage.value = "Error al cargar usuario: ${e.message}"
            }
        }
    }

    fun actualizarUsuario(
        userId: Int,
        nombre: String,
        apellido: String,
        email: String,
        telefono: String,
        password: String
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _statusMessage.value = null
            try {
                val request = UpdateUserRequestDto(
                    nombre = nombre.trim(),
                    apellido = apellido.trim(),
                    email = email.trim(),
                    telefono = telefono.trim(),
                    password = password.trim().takeIf { it.isNotEmpty() }
                )
                val usuarioActualizado = userRepository.actualizarUsuario(
                    id = userId,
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

    fun limpiarMensaje() {
        _statusMessage.value = null
    }
}