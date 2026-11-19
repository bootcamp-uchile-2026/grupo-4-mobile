// La Sobremesa
// vista de direccion
//
package com.example.lasobremesa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.repository.AddressRepository
import kotlinx.coroutines.launch

class AddressViewModel : ViewModel() {

    private val repository = AddressRepository()

    // Estado que guardará la dirección obtenida
    var direccionState by mutableStateOf<Datos_despacho?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    // Función para ir a buscar la dirección usando el ID
    fun cargarDireccion(id: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Va a buscar los datos al repositorio (ahora trae los de prueba)
                direccionState = repository.obtenerDireccion(id)
            } catch (e: Exception) {
                // Manejo de error si fuera necesario
            } finally {
                isLoading = false
            }
        }
    }
}