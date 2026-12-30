// LaSobremesa
// vista de subscripcion usuario
//
package com.example.lasobremesa.ui.viewmodel.Subscriptions

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.model.CreateSubscriptionRequestDto
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.model.UserSubscriptionResponseDto
import com.example.lasobremesa.data.network.Mapper.toLegacySubscription
import com.example.lasobremesa.data.repository.SuscripcionError
import com.example.lasobremesa.data.repository.SuscripcionException
import com.example.lasobremesa.data.repository.SuscripcionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class MySubscriptionUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isAuthenticated: Boolean = true,
    val subscription: Subscription? = null,
    val selectedPlan: Subscription? = null,
    val deliveryDays: List<Int> = listOf(),
    val maxDeliveries: Int = 0,
    val kitStyle: String = "",
    val gifts: List<String> = emptyList(),
    val addressId: Int? = null,
    val paymentMethodId: Int? = null,
    val errorMessage: String? = null,
    val createdSuccess: Boolean = false,
    val userSubscription: UserSubscriptionResponseDto? = null,
    val addresses: List<Address> = emptyList(),
    val paymentMethods: List<Payment> = emptyList(),
    val validationField: String? = null
)

class MySubscriptionViewModel(
    private val repository: SuscripcionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MySubscriptionUiState())
    val uiState: StateFlow<MySubscriptionUiState> = _uiState.asStateFlow()
    fun setUserAddressesAndPayments(
        addresses: List<Address>,
        paymentMethods: List<Payment>
    ) {
        _uiState.update {
            it.copy(
                addresses = addresses,
                paymentMethods = paymentMethods
            )
        }
    }

    fun loadMySubscription() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMySubscriptionDto()
                .onSuccess { dto ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userSubscription = dto,
                            subscription = dto?.toLegacySubscription(),
                            errorMessage = null
                        )
                    }
                }.onFailure { e ->
                    handleSessionOrError(e, fallback = "Error al cargar la suscripción")
                }
        }
    }

    fun selectPlanForWizard(plan: Subscription, maxDeliveries: Int? = null) {
        _uiState.update {
            it.copy(
                selectedPlan = plan,
                maxDeliveries = (maxDeliveries ?: it.maxDeliveries).coerceAtLeast(1),
                createdSuccess = false,
                errorMessage = null
            )
        }
    }

    fun updateDeliveryConfig(
        deliveryDays: List<Int>,
        kitStyle: String,
        gifts: List<String>,
        addressId: Int?
    ) {
        _uiState.update {
            it.copy(
                deliveryDays = deliveryDays,
                kitStyle = kitStyle,
                gifts = gifts,
                addressId = addressId,
                errorMessage = null
            )
        }
    }

    fun updatePaymentMethod(paymentMethodId: Int?) {
        _uiState.update { it.copy(paymentMethodId = paymentMethodId, errorMessage = null) }
    }

    fun submitSubscription() {
        val state = _uiState.value
        val planId = state.selectedPlan?.id?.toIntOrNull()
        val addressId = state.addressId
        val paymentMethodId = state.paymentMethodId
        if (planId == null || addressId == null || paymentMethodId == null) {
            _uiState.update { it.copy(errorMessage = "inicia sesion para suscribirte") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    validationField = null,
                    createdSuccess = false
                )
            }
            val request = CreateSubscriptionRequestDto(
                planId = planId,
                addressId = addressId,
                paymentMethodId = paymentMethodId,
                kitStyle = state.kitStyle,
                gifts = state.gifts,
                deliveryDays = state.deliveryDays
            )
            Log.d("POST", "request=$request")
            try {
                val result = repository.createMySubscription(request)
                result.onSuccess { created ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAuthenticated = true,
                            subscription = created,
                            createdSuccess = true,
                            errorMessage = null,
                            validationField = null
                        )
                    }
                }.onFailure { throwable ->
                    applyCreateSubscriptionFailure(throwable)
                }
            } catch (e: Exception) {
                applyCreateSubscriptionFailure(e)
            }
        }
    }

    private fun applyCreateSubscriptionFailure(throwable: Throwable) {
        val mapped = (throwable as? SuscripcionException)?.error
        when (mapped) {
            is SuscripcionError.Validacion -> _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = mapped.mensaje.ifBlank {
                        "Revisa tu selección de plan, kit o regalos."
                    },
                    validationField = mapped.campo
                )
            }
            is SuscripcionError.SuscripcionInactivaExistente -> _uiState.update{
                it.copy(
                    isSubmitting = false,
                    validationField = null,
                    errorMessage = "ya tienes una suscripcion activa"
                )
            }
            else -> {
                val raw = throwable.message.orEmpty()
                val friendly = when {
                    raw.contains("400") || raw.contains("Bad Request", ignoreCase = true) ->
                        "Revisa tu plan, kit, regalos o dirección antes de confirmar."

                    raw.contains("409") || raw.contains("Conflict", ignoreCase = true) ->
                        "Ya tienes una suscripcion activa."

                    raw.isBlank() -> "No se pudo validar suscripcion. Intenta nuevamente"
                    else -> raw.takeUnless {it.contains("409", ignoreCase = true)||it.contains("Conflict", ignoreCase = true)
                    }?: "No se pudo validar suscripcion. Intenta nuevamente"
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        validationField = null,
                        errorMessage = friendly
                    )
                }
            }
        }
    }
        fun handleSessionOrError(throwable: Throwable, fallback: String) {
            val isUnauthorized = throwable is HttpException && throwable.code() == 401
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSubmitting = false,
                    isAuthenticated = !isUnauthorized,
                    errorMessage = if (isUnauthorized) {
                        "No estás conectado. Inicia sesión para continuar."
                    } else {
                        throwable.message ?: fallback
                    }
                )
            }
        }
}
