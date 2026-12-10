// La Sobremesa
// vista detalle pedido
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Extraemos el id que viene en la ruta de navegación de forma segura
    private val pedidoId: Int = savedStateHandle.get<String>("pedidoId")?.toIntOrNull() ?: 0
    private val repository = OrderRepository()
    private val _pedidoState = MutableStateFlow<Order?>(null)
    val pedidoState: StateFlow<Order?> = _pedidoState.asStateFlow()

    init {
        if (pedidoId != 0) {
            obtenerDetalle(pedidoId)
        }
    }

    fun obtenerDetalle(id: Int) {
        viewModelScope.launch {
           try {
                val respuesta = repository.obtenerPedidoPorId(id)
                        // RetrofitClient.instance.create(LaSobremesaApiService::class.java).ObtenerPedidoPorId(id)
                _pedidoState.value = respuesta
            } catch (e: Exception) {
                e.printStackTrace()
                _pedidoState.value = null
            }
        }
    }
}
