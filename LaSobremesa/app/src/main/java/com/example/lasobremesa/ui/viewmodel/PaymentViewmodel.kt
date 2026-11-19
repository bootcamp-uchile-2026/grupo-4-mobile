// La Sobremesa
// vista de metodos de pago de usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.data.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PaymentUiState {
    object Loading : PaymentUiState
    data class Success(val paymentMethods: List<Payment>) : PaymentUiState
    data class Error(val message: String) : PaymentUiState
}

class PaymentViewModel: ViewModel() {
    private val paymentRepository: PaymentRepository = PaymentRepository()

    private val _payUiState = MutableStateFlow<PaymentUiState>(PaymentUiState.Loading)
    val payUiState: StateFlow<PaymentUiState> = _payUiState.asStateFlow()

    init {
        loadPaymentMethods()
    }

    fun loadPaymentMethods() {
        viewModelScope.launch {
            _payUiState.value = PaymentUiState.Loading
            try {
                // Aquí llamas a tu repositorio. Como vimos en tu imagen, puedes
                // adaptar esto según si traes una lista o un elemento por ID.
                // Supongamos que tu repositorio te devuelve una lista:
                val methods = listOf(
                    paymentRepository.obtenerMetodoPagoPorId(1) // Ejemplo usando tu función existente
                   // paymentRepository.obtenerMetodoPagoPorId(2)
                )
                _payUiState.value = PaymentUiState.Success(methods)
            } catch (e: Exception) {
                _payUiState.value = PaymentUiState.Error(e.localizedMessage ?: "Error al cargar métodos de pago")
            }
        }
    }
}
