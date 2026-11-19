// LaSobremesa
// vista de la suscripcion del usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.repository.SubscriptionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SubscriptionViewModel(
    private val subscriptionRepository: SubscriptionRepository = SubscriptionRepository()
) : ViewModel() {

    // Estado inicial vacío o genérico mientras carga el repositorio
    private val _uiState = MutableStateFlow<Subscription?>(null)
    val uiState: StateFlow<Subscription?> = _uiState.asStateFlow()

    init {
        loadSubscriptionData()
    }

    fun loadSubscriptionData() {
        viewModelScope.launch {
            subscriptionRepository.getSubscriptionDetails().onSuccess { subscription ->
                _uiState.value = subscription
            }
        }
    }

    fun togglePauseSubscription() {
        _uiState.update { currentState ->
            currentState?.let {
                val newStatus = if (it.status.uppercase() == "ACTIVA") "PAUSADA" else "ACTIVA"
                it.copy(status = newStatus)
            }
        }
    }

    fun cancelSubscription() {
        _uiState.update { currentState ->
            currentState?.copy(status = "CANCELADA")
        }
    }
}
