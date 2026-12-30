//LaSobremesa
//vista de productos favoritos
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.network.Mapper.toDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {

    private val _productos = MutableStateFlow<List<Product>>(emptyList())
    val productos: StateFlow<List<Product>> = _productos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        cargarFavoritosTopVentas()
    }

    fun cargarFavoritosTopVentas() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = RetrofitClient.apiService.obtenerProductosmasvendidos(
                    orden = "ventas",
                    limite = 5
                )
                _productos.value = response.productos
                    .map { it.toDomain() }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Error al cargar productos favoritos"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
