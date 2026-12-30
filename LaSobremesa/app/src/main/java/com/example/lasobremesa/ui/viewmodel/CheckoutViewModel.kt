// LaSobremesa
// vista de checkout
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.CreateCheckoutDto
import com.example.lasobremesa.data.repository.CartRepository
import com.example.lasobremesa.data.repository.CheckoutRepository
import com.example.lasobremesa.ui.state.CheckoutResumenUi
import com.example.lasobremesa.ui.state.CheckoutStep
import com.example.lasobremesa.ui.state.CheckoutUiState
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.firstOrNull

class CheckoutViewModel(
    private val checkoutRepository: CheckoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        cargarDatosCheckout()
        observarSubtotalCarrito()
    }
    private fun observarSubtotalCarrito() {
        viewModelScope.launch {
            CartRepository.cartItems.collect { items ->
                val subtotalCarrito = items.sumOf { item ->
                    if (item.subtotal > 0) item.subtotal else item.unitPrice * item.cantidad
                }
                _uiState.update { current ->
                    current.copy(subtotalReferencia = subtotalCarrito)
                }
            }
        }
    }
    fun cargarDatosCheckout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Ejecuta ambas consultas en paralelo
            val direccionesDeferred = async { checkoutRepository.getDirecciones() }
            val metodosDeferred = async { checkoutRepository.getMetodosPago() }

            val direccionesResult = direccionesDeferred.await()
            val metodosResult = metodosDeferred.await()

            val error = direccionesResult.exceptionOrNull()?.message
                ?: metodosResult.exceptionOrNull()?.message

            val direcciones = direccionesResult.getOrDefault(emptyList())
            val metodos = metodosResult.getOrDefault(emptyList())

            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    direcciones = direcciones,
                    metodosPago = metodos,
                    direccionSeleccionadaId = current.direccionSeleccionadaId
                        ?: direcciones.firstOrNull ()?.id
                        ?: direcciones.firstOrNull()?.id,
                    metodoPagoId = current.metodoPagoId
                        ?: metodos.firstOrNull { it.esPredeterminado }?.id
                        ?: metodos.firstOrNull()?.id,
                    subtotalReferencia = current.subtotalReferencia,
                    errorMessage = error
                )
            }
        }
    }

    fun onSelectStep(step: CheckoutStep){
        _uiState.update { it.copy(pasoActual = step) }
    }

    fun onSelectEntrega(entregaId: Int){
        _uiState.update {it.copy(metodoEntregaId = entregaId)}
    }

    fun seleccionarDireccion(id: Int) {
        _uiState.update { it.copy(direccionSeleccionadaId = id) }
    }
    fun setSubtotalReferencia(subtotal: Int){
        _uiState.update { it.copy(subtotalReferencia = subtotal)}
    }
    fun seleccionarMetodoPago(id: Int) {
        _uiState.update { it.copy(metodoPagoId = id) }
    }
    fun confirmarPedido() {
        val direccionId = _uiState.value.direccionSeleccionadaId
        val metodoPagoId = _uiState.value.metodoPagoId

        if (direccionId == null || metodoPagoId == null) {
            _uiState.update {
                it.copy(errorMessage = "Selecciona una dirección y un método de pago.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val result = checkoutRepository.confirmarPedido(direccionId, metodoPagoId)

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        pedidoCreado = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "No se pudo confirmar el pedido."
                    )
                }
            }
        }
    }

    fun limpiarError() { _uiState.update { it.copy(errorMessage = null) } }

    fun irAPasoPago() {
        val state = _uiState.value
        val direccionId = state.direccionSeleccionadaId
        val metodoEntregaId = state.metodoEntregaId

        _uiState.update {
            it.copy(
                pasoActual = CheckoutStep.PAGO,
                errorMessage = null,
                resumen = null,
                puedeConfirmarCompra = false,
                problemasResumen = emptyList(),
                isLoadingResumen = true
            )
        }

        viewModelScope.launch {
            val result = checkoutRepository.obtenerResumenCheckout(
                direccionId = direccionId,
                metodoEntregaId = metodoEntregaId
            )

            result.onSuccess { dto ->
                val resumenUi = CheckoutResumenUi(
                    subtotal = dto.subtotal,
                    costoEnvio = dto.costoEnvio,
                    total = dto.total,
                    entregaEstimada = dto.entregaEstimada
                )
                _uiState.update {
                    it.copy(
                        isLoadingResumen = false,
                        resumen = resumenUi,
                        problemasResumen = emptyList(),
                        puedeConfirmarCompra = true,
                        errorMessage = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoadingResumen = false,
                        resumen = null,
                        puedeConfirmarCompra = false,
                        errorMessage = error.message ?: "No se pudo validar el resumen del checkout."
                    )
                }
            }
        }
    }

    fun volverADireccion() {
        _uiState.update {
            it.copy(
                pasoActual = CheckoutStep.DIRECCION,
                resumen = null,
                puedeConfirmarCompra = false,
                problemasResumen = emptyList(),
                errorMessage = null
            )
        }
    }

    fun volverAEntrega() {
        _uiState.update {
            it.copy(
                pasoActual = CheckoutStep.ENTREGA,
                resumen = null,
                puedeConfirmarCompra = false,
                problemasResumen = emptyList(),
                errorMessage = null
            )
        }
    }

    fun confirmarPedido(request: CreateCheckoutDto, requestId: String? = null) {
        val state = _uiState.value
        if (!state.puedeConfirmarCompra || state.isSubmitting) return

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val result = checkoutRepository.confirmarCheckout(
                request = request,
                requestId = requestId
            )

            result.onSuccess { pedidoUi ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = null,
                        pedidoCreado = pedidoUi
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "No pudimos procesar tu pago."
                    )
                }
            }
        }
    }


} //finclas checkoutVM


