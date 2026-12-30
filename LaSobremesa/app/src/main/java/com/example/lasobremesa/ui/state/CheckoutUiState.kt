//LaSobremesa
// pasos de checkout
//
package com.example.lasobremesa.ui.state

enum class CheckoutStep(val index: Int, val label: String) {
    DIRECCION(1, "Dirección"),
    ENTREGA(2, "Entrega"),
    PAGO(3, "Pago")
}

data class DireccionItemUi(
    val id: Int,
    val texto: String
)

data class MetodoEntregaItemUi(
    val id: Int,
    val nombre: String,
    val detalle: String,
    val costoBase: Int
)

data class MetodoPagoItemUi(
    val id: Int,
    val alias: String,
    val marca: String,
    val ultimosCuatro: String,
    val titular: String,
    val esPredeterminado: Boolean,
    val vencida: Boolean
)

data class CheckoutResumenUi(
    val subtotal: Int? = null,
    val costoEnvio: Int? = null,
    val total: Int? = null,
    val entregaEstimada: String? = null
)
data class PedidoCreadoUi(
    val pedidoId: Int,
    val numeroTexto: String,
    val direccionTexto: String,
    val entregaTexto: String,
    val metodoPagoTexto: String,
    val totalTexto: String
)

data class CheckoutUiState(
    val pasoActual: CheckoutStep = CheckoutStep.DIRECCION,
    val direcciones: List<DireccionItemUi> = emptyList(),
    val direccionSeleccionadaId: Int? = null,
    val metodosEntrega: List<MetodoEntregaItemUi> = listOf(
        MetodoEntregaItemUi(1, "Estándar", "Llega en 2-3 días hábiles", 3000),
        MetodoEntregaItemUi(2, "Express", "Llega en 24-48 horas", 5000)
    ),
    val metodoEntregaId: Int = 1,
    val metodosPago: List<MetodoPagoItemUi> = emptyList(),
    val metodoPagoId: Int? = null,
    val subtotalReferencia: Int = 0,
    val resumen: CheckoutResumenUi? = null,
    val isLoadingResumen: Boolean = false,
    val puedeConfirmarCompra: Boolean = false,
    val problemasResumen: List<String> = emptyList(),
    val pedidoCreado: PedidoCreadoUi? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)
