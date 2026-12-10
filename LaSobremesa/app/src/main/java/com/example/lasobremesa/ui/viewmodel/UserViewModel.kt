// La Sobremesa
// vista de datos usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.repository.AddressRepository
import com.example.lasobremesa.data.session.SessionProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository = UserRepository(RetrofitClient.apiService),
    private val addressRepository: AddressRepository = AddressRepository()
) : ViewModel() {

    // --- ESTADO DEL USUARIO ---
    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()

    // --- ESTADO DE LAS DIRECCIONES ---
    private val _addressState = MutableStateFlow<List<Datos_despacho>>(emptyList())
    val addressState: StateFlow<List<Datos_despacho>> = _addressState.asStateFlow()

    private val sessionManager = SessionProvider.userSessionManager

    init {
        val activeUserId = sessionManager.currentUserId
        if (activeUserId != null) {
            loadUserData(activeUserId)
            loadUserAddresses(activeUserId)
        }
    }

    fun loadUserData(userId: Int? = sessionManager.currentUserId) {
        val activeUserid = userId ?: return
        viewModelScope.launch {
            try {
                _userState.value = userRepository.obtenerUsuarioPorId(activeUserid)
            } catch (e: Exception) {
                _userState.value = null
            }
        }
    }

    fun loadUserAddresses(userId: Int? = sessionManager.currentUserId) {
        val activeUserid = userId ?: return
        viewModelScope.launch {
            try {
                // Usamos 'addressRepository' en minúscula (la instancia del constructor)
                val direccion = addressRepository.obtenerDireccion(activeUserid)
                // Usamos 'listOf' con 'l' minúscula
                _addressState.value = listOf(direccion)
            } catch (e: Exception) {
                // Manejo de errores
            }
        }
    }
}