// LaSobremesa
// carga y expone estado suscripciones
//
package com.example.lasobremesa.ui.viewmodel.Subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.repository.SuscripcionError
import com.example.lasobremesa.data.repository.SuscripcionException
import com.example.lasobremesa.data.repository.SuscripcionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubscriptionUiState(
    val isLoading: Boolean = false,
    val subscriptions: List<Subscription> = emptyList(),
    val maxDeliveriesById: Map<String, Int> = emptyMap(),
    val errorMessage: String? = null,
    val validationField: String? = null,
    val requiresAuth: Boolean = false,
    val inactiveSubscriptionDialogMessage: String? = null,
    val subscriptionCreated: Boolean = false
)

class SubscriptionViewModel(
    private val repository: SuscripcionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    init {
        loadSubscriptions()
    }

    fun clearSubscriptionErrors() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                validationField = null,
                inactiveSubscriptionDialogMessage = null
            )
        }
    }

    fun loadSubscriptions() {
        viewModelScope.launch {
            clearSubscriptionErrors()
            _uiState.update { it.copy(isLoading = true) }

            repository.getSubscriptionsWithMaxDeliveries()
                .onSuccess { (list, maxDeliveriesMap) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            subscriptions = list,
                            maxDeliveriesById = maxDeliveriesMap,
                            errorMessage = null,
                            validationField = null,
                            inactiveSubscriptionDialogMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    applySubscriptionError(
                        throwable = throwable,
                        fallbackMessage = "No se pudieron cargar las suscripciones. Revisa tu conexión."
                    )
                }
        }
    }

    private fun applySubscriptionError(throwable: Throwable, fallbackMessage: String) {
        val mappedError = (throwable as? SuscripcionException)?.error
        _uiState.update { state ->
            when (mappedError) {
                is SuscripcionError.SuscripcionInactivaExistente -> state.copy(
                    isLoading = false,
                    errorMessage = null,
                    validationField = null,
                    inactiveSubscriptionDialogMessage = mappedError.mensaje
                )
                is SuscripcionError.Validacion -> state.copy(
                    isLoading = false,
                    errorMessage = mappedError.mensaje,
                    validationField = mappedError.campo,
                    inactiveSubscriptionDialogMessage = null
                )
                is SuscripcionError.NoAutenticado -> state.copy(
                    isLoading = false,
                    requiresAuth = true,
                    errorMessage = mappedError.mensaje
                )
                is SuscripcionError.Prohibido -> state.copy(
                    isLoading = false,
                    errorMessage = mappedError.mensaje
                )
                is SuscripcionError.NoEncontrado -> state.copy(
                    isLoading = false,
                    errorMessage = mappedError.mensaje
                )
                is SuscripcionError.SinConexion -> state.copy(
                    isLoading = false,
                    errorMessage = mappedError.mensaje
                )
                is SuscripcionError.Inesperado -> state.copy(
                    isLoading = false,
                    errorMessage = mappedError.mensaje
                )
                null -> state.copy(
                    isLoading = false,
                    errorMessage = fallbackMessage
                )
            }
        }
    }
}

