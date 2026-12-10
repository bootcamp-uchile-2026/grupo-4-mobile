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
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.OrderRepository
import com.example.lasobremesa.data.repository.SuscripcionRepository
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.session.SessionProvider.userSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiState(
    val userId: Int? = null,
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
    private val subscriptionRepository = SuscripcionRepository(RetrofitClient.apiService)
    private val userRepository = UserRepository(RetrofitClient.apiService)

    init {
        observarSesionUsuario()
        obtenerPedidosRecientes()
        obtenerSuscripcion()
     //   obtenerUsuario()
    }

    private fun observarSesionUsuario() {
        viewModelScope.launch {
            //flow real que exponga usersessionmanager
            userSessionManager.sessionState.collect { session ->
                android.util.Log.d ("Accountvm", "sesion userId=${session.userId} session=$session")
                val currentId = session.userId
                _uiState.update { it.copy(userId = currentId)}
                if (currentId != null){
                    obtenerUsuario(currentId)
                }
            }
        }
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
             val result = subscriptionRepository.getSubscriptions()
             result.onSuccess { suscriptions ->
                 _uiState.update { currentState ->
                     currentState.copy(subscription = suscriptions.firstOrNull())
                   }
            }
        }
    }
    fun obtenerUsuario(userId: Int? = userSessionManager.currentUserId) {
        viewModelScope.launch {
            android.util.Log.e("Accountvm", "antes de val de obtenerusuario usuario param=${userId} session=${userSessionManager.currentUserId}")
            val id = userId ?: userSessionManager.currentUserId ?: return@launch
            try {
                // Llama a tu función del repositorio que trae la información del usuario
                val user = userRepository.obtenerUsuarioPorId(id)
                _uiState.update { current ->
                    current.copy(
                        userId = id,
                        userName = user.name.orEmpty()
                    )
                }
            } catch (e: Exception) {
                // Manejo de error si falla
                android.util.Log.e("Accountvm", "error id=$id",e)
                _uiState.update { current ->
                    current.copy(userId = id)
                }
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
