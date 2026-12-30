package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.model.CheckoutResumenResponse
import com.example.lasobremesa.data.model.CreateCheckoutDto
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.data.model.ResumenCheckoutDto
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.network.RetrofitClient.apiService
import com.example.lasobremesa.ui.state.CheckoutResumenUi
import com.example.lasobremesa.ui.state.DireccionItemUi
import com.example.lasobremesa.ui.state.MetodoPagoItemUi
import com.example.lasobremesa.ui.state.PedidoCreadoUi
import kotlin.coroutines.cancellation.CancellationException

class CheckoutRepository(
    private val addressRepository: AddressRepository = AddressRepository(),
    private val paymentRepository: PaymentRepository = PaymentRepository(RetrofitClient.apiService)
) {
    suspend fun getDirecciones(): Result<List<DireccionItemUi>> {
        return try {
            val addresses: List<Address> = addressRepository.obtenerMisDirecciones()
            val items = addresses.map { addr ->
                val direccionFormateada = listOfNotNull(
                    "${addr.street} ${addr.number}".trim().takeIf { it.isNotEmpty() },
                    addr.commune.takeIf { it.isNotBlank() },
                    addr.city.takeIf { it.isNotBlank() },
                    addr.region.takeIf { it.isNotBlank() }
                ).joinToString(", ")

                DireccionItemUi(
                    id = addr.id,
                    texto = direccionFormateada
                )
            }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMetodosPago(): Result<List<MetodoPagoItemUi>> {
        return try {
            val payments: List<Payment> = paymentRepository.obtenerMetodosPago()
            val items = payments.map { payment ->
                MetodoPagoItemUi(
                    id = payment.id,
                    alias = payment.alias,
                    marca = payment.brand,
                    ultimosCuatro = payment.lastFour,
                    vencida = payment.expired,
                    esPredeterminado = payment.default,
                    titular = payment.titular
                )
            }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmarPedido(
        direccionId: Int,
        metodoPagoId: Int
    ): Result<Unit> {
        return try {
            // Aquí conectas tu endpoint POST para crear el pedido cuando lo tengas listo
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun confirmarCheckout(
        request: CreateCheckoutDto,
        requestId: String? = null
    ): Result<PedidoCreadoUi> {
        return try {
            val response = apiService.confirmarCheckout(
                request = request,
                requestId = requestId
            )
            val confirmacion = response.confirmacion
            val pedidoUi = PedidoCreadoUi(
                pedidoId = response.pedido.id,
                numeroTexto = "#${confirmacion.numeroPedido}",
                entregaTexto = confirmacion.entregaEstimada.orEmpty(),
                direccionTexto = confirmacion.direccion.orEmpty(),
                metodoPagoTexto = response.pago.estado,
                totalTexto = response.pedido.totalPrice.toString()
            )
            Result.success(pedidoUi)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            android.util.Log.e("Checkout", "POST code=${e.code()} body=$errorBody",e)
            val mensaje = when (e.code()) {
                402 -> "No pudimos procesar tu pago. Tu tarjeta fue rechazada."
                400 -> "Datos inválidos o el carrito está vacío."
                401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
                404 -> "La dirección o el método de entrega no existe."
                else -> "No pudimos procesar tu pago."
            }
            Result.failure(Exception(mensaje))
        } catch (e: Exception) {
            Result.failure(Exception("No pudimos procesar tu pago. Revisa tu conexión."))
        }
    }
    suspend fun obtenerResumenCheckout(
        direccionId: Int?,
        metodoEntregaId: Int?,
        requestId: String? = null
    ): Result<CheckoutResumenUi> {
        return try {
            val response = apiService.obtenerResumenCheckout(
                request = ResumenCheckoutDto(
                    direccionId = direccionId,
                    metodoEntregaId = metodoEntregaId
                ),
                requestId = requestId
            )
            Result.success(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: retrofit2.HttpException) {
            val mensaje = when (e.code()) {
                400 -> "Revisa tu carrito, dirección o método de entrega."
                401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
                404 -> "No encontramos la dirección o el método de entrega."
                else -> "No se pudo calcular el resumen del checkout."
            }
            Result.failure(Exception(mensaje))
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo calcular el resumen. Revisa tu conexión."))
        }
    }
}