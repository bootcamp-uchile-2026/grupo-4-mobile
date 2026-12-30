// La Sobremesa
// vista de direccion
//
package com.example.lasobremesa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.repository.AddressRepository
import kotlinx.coroutines.launch

class AddressViewModel : ViewModel() {
    private val repository = AddressRepository()
    // Estado que guardará la dirección obtenida
    var direccionState by mutableStateOf<Address?>(null)
        private set
    var direccionesList by mutableStateOf<List<Address>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    // Función para ir a buscar la dirección usando el ID
    fun cargarDireccion(id: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                val direcciones = repository.obtenerMisDirecciones()
                direccionesList = direcciones
                direccionState = direcciones.firstOrNull { it.esPredeterminado}
                    ?: direcciones.firstOrNull()
            } catch (e: Exception) {
            } finally {
                isLoading = false
            }
        }
    }
}