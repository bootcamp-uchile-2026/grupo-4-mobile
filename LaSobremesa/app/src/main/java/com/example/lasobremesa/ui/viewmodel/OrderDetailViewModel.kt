// La Sobremesa
// vista detalle pedido
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val pedidoId: Int = savedStateHandle.get<String>("pedidoId")?.toIntOrNull() ?: 0
    private val repository = OrderRepository(RetrofitClient.apiService)

    private val _pedidoState = MutableStateFlow<Order?>(null)
    val pedidoState: StateFlow<Order?> = _pedidoState.asStateFlow()
    private val _isLoading = MutableStateFlow(pedidoId > 0)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        if (pedidoId > 0) {
            obtenerDetalle(pedidoId)
        } else { _isLoading.value = false}
    }
    fun obtenerDetalle(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val historialResult = repository.obtenerMiHistorialDePedidos()
            val pedidoBase = historialResult.getOrNull()?.firstOrNull { it.id == id }

            if (pedidoBase == null) {
                _pedidoState.value = null
                _isLoading.value = false
                return@launch
            }

            repository.obtenerDetallePedido(id)
                .onSuccess { items ->
                    _pedidoState.value = pedidoBase.copy(items = items)
                }
                .onFailure { e ->
                    e.printStackTrace()
                    // Si fallan los ítems, al menos conservamos la cabecera del pedido
                    _pedidoState.value = pedidoBase
                }
        }
    }
}

