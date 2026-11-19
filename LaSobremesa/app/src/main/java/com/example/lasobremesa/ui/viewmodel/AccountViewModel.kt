// LaSobremesa
// la vista de la cuenta del usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.repository.OrderRepository
import com.example.lasobremesa.data.repository.SubscriptionRepository
import com.example.lasobremesa.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiState(
    val userName: String = "",
    val proximaCajaEntrega: String = "",
    val proximaCajaCobro: String = "",
    val ultimoPedidoId: String = "",
    val ultimoPedidoEstado: String = "",
    val pedidos: List<Order> = emptyList(),
    val selectedOrder: Order? = null,
    val subscription: Subscription? = null
)

class AccountViewModel : ViewModel() {
    var selectedTabIndex by mutableIntStateOf(0)
        private set
    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    // Instancias tu repositorio
    //private val orderRepository = OrderRepository(RetrofitClient.apiService)
    private val orderRepository = OrderRepository()
    private val subscriptionRepository = SubscriptionRepository()
    private val userRepository = UserRepository()

    init {
        obtenerPedidosRecientes()
        obtenerSuscripcion()
        obtenerUsuario()
    }

    fun obtenerPedidosRecientes() {
        viewModelScope.launch {
            try {
                // Llama a la función del repositorio que creamos antes
                val listaDePedidos = orderRepository.obtenerPedidos()

                // Actualiza el estado con la lista obtenida
                _uiState.value = _uiState.value.copy(pedidos = listaDePedidos)
            } catch (e: Exception) {
                // Manejo de error si falla la red
            }
        }
    }
    fun obtenerSuscripcion(){
        viewModelScope.launch {
             val result = subscriptionRepository.getSubscriptionDetails()
             result.onSuccess { subscription ->
                 _uiState.update { currentState ->
                     currentState.copy(subscription = subscription)
                   }
            }
        }
    }
    fun obtenerUsuario() {
        viewModelScope.launch {
            try {
                // Llama a tu función del repositorio que trae la información del usuario
                val user = userRepository.obtenerUsuarioPorId(1)
                // futuro sera el idusuario de cuando ingrese

                // Actualizas el estado con el nombre obtenido
                _uiState.update { currentState ->
                    currentState.copy(userName = user.name) // Asegúrate de usar la propiedad correcta de tu modelo
                }
            } catch (e: Exception) {
                // Manejo de error si falla
            }
        }
    }

    fun togglePauseSubscription(){}
    fun cancelSubscription(){}

    fun updateSelectedIndex(index: Int) {
        selectedTabIndex = index
    }
    fun selectOrder(order: Order?) {
        _uiState.value = _uiState.value.copy(selectedOrder = order)
    }
}
