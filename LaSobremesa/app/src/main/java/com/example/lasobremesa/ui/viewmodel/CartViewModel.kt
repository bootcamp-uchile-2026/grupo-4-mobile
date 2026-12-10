// LaSobremesa
// la vista del menu del carrito
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.CartRepository
import com.example.lasobremesa.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<Cart_Item> = emptyList(),
    val isLoading: Boolean = false,
    val productsList: List<Product> = emptyList<Product>()
) {
    val subtotal: Int
        get() = items.sumOf { it.subtotal * it.quantity }
    val totalItemsCount: Int
        get() = items.sumOf { it.quantity }
}

class CartViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()
    val cartItems: StateFlow<List<Cart_Item>> = CartRepository.cartItems
    private val productRepository = ProductRepository()

    init {
        // Carga los ítems del carrito automáticamente al iniciar el ViewModel
        CartRepository.fetchCartItems()
        fetchCartWithProducts()
    }

    private fun fetchCartWithProducts(){
        viewModelScope.launch {
            _uiState.update {it.copy(isLoading = true)}
            try {
                val products = productRepository.getProducts()
                _uiState.update { it.copy(productsList = products, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {it.copy(isLoading = false)}
            }
        }
    }

    // Función para obtener los ítems desde la API del servidor
    /*fun fetchCartItems() {
        viewModelScope.launch {
            try {
                // Realiza la llamada GET al endpoint /carrito/items
                val response = RetrofitClient.apiService.obteneritemdelCarrito()
                if (response.isSuccessful) {
                    response.body()?.let { itemsList ->
                        // Actualiza el valor en el repositorio o estado global
                        CartRepository.setCartItems(itemsList)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }*/

    fun updateQuantity(itemId: Int, quantity: Int) {
        CartRepository.updateQuantity(itemId, quantity)
    }

    fun removeItem(itemId: Int) {
        CartRepository.removeItem(itemId)
    }

    fun getTotalPrice(): Int {
        return cartItems.value.sumOf { it.subtotal }
    }
}
