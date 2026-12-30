// la Sobremesa
// define estructura checkout
//
package com.example.lasobremesa.data.model

// de POst resumen
data class ResumenCheckoutDto(
    val direccionId: Int? = null,
    val metodoEntregaId: Int? = null
)
// respondse 200 de post resumen

data class CheckoutResumenResponse(
    val items: List<ResumenItemDto> = emptyList(),
    val totalItems: Int = 0,
    val subtotal: Int = 0,
    val metodoEntrega: MetodoEntregaResumenDto? = null,
    val costoEnvio: Int = 0,
    val total: Int = 0,
    val problemas: List<String> = emptyList(),
    val puedeConfirmar: Boolean = true
)

data class ResumenItemDto(
    val itemId: Int,
    val itemName: String,
    val unitPrice: Int,
    val quantity: Int,
    val subtotal: Int,
    val stockDisponible: Int = 0,
    val disponible: Boolean = true
)

data class MetodoEntregaResumenDto(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val costo: Int,
    val gratis: Boolean,
    val diasEstimadosMin: Int,
    val diasEstimadosMax: Int,
    val disponible: Boolean,
    val motivoNoDisponible: String? = null
)
// de POST
data class CreateCheckoutDto(
    val direccionId: Int,
    val metodoEntregaId: Int,
    val metodoPagoId: Int,
    val datosFacturacion: DatosFacturacionDto? = null
)
data class DatosFacturacionDto(
    val nombreCompleto: String,
    val rut: String,
    val giro: String,
    val direccion: String
)
// Response 201 de POST /checkout
data class CheckoutConfirmacionResponse(
    val pedido: PedidoResponseDto,
    val pago: PagoResponseDto,
    val confirmacion: ConfirmacionResponseDto
)

data class PedidoResponseDto(
    val id: Int,
    val usuarioId: Int,
    val items: List<PedidoItemDto> = emptyList(),
    val totalItems: Int,
    val subtotal: Int,
    val costoEnvio: Int,
    val totalPrice: Int,
    val direccionId: Int,
    val metodoEntregaId: Int,
    val estado: String,
    val fechaCreacion: String
)

data class PedidoItemDto(
    val id: Int,
    val productoId: Int,
    val productoNombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Int
)
data class PagoResponseDto(
    val id: Int,
    val estado: String,
    val monto: Int,
    val referencia: String? = null,
    val metodoPagoId: Int? = null
)

data class ConfirmacionResponseDto(
    val numeroPedido: Int,
    val mensaje: String,
    val detalleEmail: String? = null,
    val entregaEstimada: String? = null,
    val direccion: String? = null,
    val codigoSeguimiento: String? = null,
    val acciones: List<String> = emptyList()
)

// response 201 de post chechout
