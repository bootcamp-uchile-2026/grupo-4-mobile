// La Sobremesa
// vista de metodos de pago de usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.data.network.RetrofitClient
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

class PaymentViewModel (
    private val paymentRepository: PaymentRepository = PaymentRepository(RetrofitClient.apiService)
) : ViewModel() {
        private val _payUiState = MutableStateFlow<PaymentUiState>(PaymentUiState.Loading)
        val payUiState: StateFlow<PaymentUiState> = _payUiState.asStateFlow()

        init {
            loadPaymentMethods()
        }

    fun loadPaymentMethods() {
        viewModelScope.launch {
            _payUiState.value = PaymentUiState.Loading
            try {
                val methods = paymentRepository.obtenerMetodosPago()
                _payUiState.value = PaymentUiState.Success(methods)
            } catch (e: Exception) {
                _payUiState.value = PaymentUiState.Error(e.localizedMessage ?: "Error al cargar métodos de pago")
            }
        }
    }
}
