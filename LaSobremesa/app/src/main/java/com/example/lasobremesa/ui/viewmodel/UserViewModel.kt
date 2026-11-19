// La Sobremesa
// vista de datos usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.repository.AddressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val addressRepository: AddressRepository = AddressRepository()
) : ViewModel() {

    // --- ESTADO DEL USUARIO ---
    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()

    // --- ESTADO DE LAS DIRECCIONES ---
    private val _addressState = MutableStateFlow<List<Datos_despacho>>(emptyList())
    val addressState: StateFlow<List<Datos_despacho>> = _addressState.asStateFlow()

    init {
        loadUserData()
        loadUserAddresses(userId = 1)
    }

    fun loadUserData() {
        viewModelScope.launch {
            _userState.value = userRepository.obtenerUsuarioPorId(1)
        }
    }

    fun loadUserAddresses(userId: Int) {
        viewModelScope.launch {
            try {
                // Usamos 'addressRepository' en minúscula (la instancia del constructor)
                val direccion = addressRepository.obtenerDireccion(userId)
                // Usamos 'listOf' con 'l' minúscula
                _addressState.value = listOf(direccion)
            } catch (e: Exception) {
                // Manejo de errores
            }
        }
    }
}
