// La Sobremesa
// vista de datos usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.User
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.repository.AddressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.lasobremesa.data.session.SessionProvider

class UserViewModel(
    private val userRepository: UserRepository = UserRepository(RetrofitClient.apiService),
    private val addressRepository: AddressRepository = AddressRepository()
) : ViewModel() {

    // --- ESTADO DEL USUARIO ---
    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()
    // --- ESTADO DE LAS DIRECCIONES ---
    private val _addressState = MutableStateFlow<List<Address>>(emptyList())
    val addressState: StateFlow<List<Address>> = _addressState.asStateFlow()

    init {
        loadUserData()
        loadUserAddresses()
    }
    fun loadSessionData() {
        loadUserData()
        loadUserAddresses()
    }
    fun logout() {
        viewModelScope.launch {
            SessionProvider.userSessionManager.clear()
            _userState.value = null
            _addressState.value = emptyList()
        }
    }
    fun loadUserData() {
        viewModelScope.launch {
            try {
                _userState.value = userRepository.obtenerMiPerfil()
            } catch (e: Exception) {
                _userState.value = null
            }
        }
    }
    fun loadUserAddresses() {
        viewModelScope.launch {
            try {
                val direcciones = addressRepository.obtenerMisDirecciones()
                _addressState.value = direcciones
            } catch (e: Exception) {
                _addressState.value = emptyList()
            }
        }
    }
}
