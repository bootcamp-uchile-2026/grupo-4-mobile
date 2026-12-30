//LaSobremesa
// pantalla de checkout de compra
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.ui.state.CheckoutResumenUi
import com.example.lasobremesa.ui.state.CheckoutStep
import com.example.lasobremesa.ui.state.CheckoutUiState
import com.example.lasobremesa.ui.state.DireccionItemUi
import com.example.lasobremesa.ui.state.MetodoEntregaItemUi
import com.example.lasobremesa.ui.state.PedidoCreadoUi

@Composable
fun CheckoutScreen(
    uiState: CheckoutUiState,
    onBack: () -> Unit,
    onSelectStep: (CheckoutStep) -> Unit,
    onSelectDireccion: (Int) -> Unit,
    onSelectEntrega: (Int) -> Unit,
    onSelectPago: (Int) -> Unit,
    onConfirmarCompra: () -> Unit,
    onVerPedido: (Int) -> Unit,
    onVolverInicio: () -> Unit
) {
    val pedido = uiState.pedidoCreado
    if (pedido != null) {
        ConfirmacionPedidoContent(
            pedido = pedido,
            onVerPedido = onVerPedido,
            onVolverInicio = onVolverInicio
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("< Volver") }
            Spacer(Modifier.weight(1f))
            Text("Checkout", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CheckoutStep.entries.forEach { step ->
                FilterChip(
                    selected = uiState.pasoActual == step,
                    onClick = { onSelectStep(step) },
                    label = { Text("${step.index}. ${step.label}") }
                )
            }
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        when (uiState.pasoActual) {
            CheckoutStep.DIRECCION -> PasoDireccionScreen(
                direcciones = uiState.direcciones,
                seleccionadaId = uiState.direccionSeleccionadaId,
                onSelect = onSelectDireccion,
                onSiguiente = { onSelectStep(CheckoutStep.ENTREGA) }
            )

            CheckoutStep.ENTREGA -> PasoEntregaScreen(
                metodosEntrega = uiState.metodosEntrega,
                seleccionadoId = uiState.metodoEntregaId,
                resumen = uiState.resumen,
                subtotalReferencia = uiState.subtotalReferencia,
                onSelect = onSelectEntrega,
                onSiguiente = { onSelectStep(CheckoutStep.PAGO) }
            )

            CheckoutStep.PAGO -> PasoPagoScreen(
                uiState = uiState,
                onSelectPago = onSelectPago,
                onConfirmarCompra = onConfirmarCompra
            )
        }
    }
}

@Composable
private fun PasoDireccionScreen(
    direcciones: List<DireccionItemUi>,
    seleccionadaId: Int?,
    onSelect: (Int) -> Unit,
    onSiguiente: () -> Unit
) {
    Text("Dirección de entrega", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    if (direcciones.isEmpty()) {
        Text("No hay direcciones cargadas.", style = MaterialTheme.typography.bodyMedium)
    } else {
        direcciones.forEach { dir ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = dir.id == seleccionadaId,
                    onClick = { onSelect(dir.id) }
                )
                Text(dir.texto, modifier = Modifier.weight(1f))
            }
        }
    }

    Button(
        onClick = onSiguiente,
        enabled = seleccionadaId != null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Continuar a entrega")
    }
}

@Composable
private fun PasoEntregaScreen(
    metodosEntrega: List<MetodoEntregaItemUi>,
    seleccionadoId: Int,
    resumen: CheckoutResumenUi?,
    subtotalReferencia: Int,
    onSelect: (Int) -> Unit,
    onSiguiente: () -> Unit
) {
    Text("Tipo de despacho", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    metodosEntrega.forEach { metodo ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            RadioButton(
                selected = metodo.id == seleccionadoId,
                onClick = { onSelect(metodo.id) }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(metodo.nombre, fontWeight = FontWeight.Medium)
                Text(metodo.detalle, style = MaterialTheme.typography.bodySmall)
            }
            Text("$${metodo.costoBase}", fontWeight = FontWeight.SemiBold)
        }
    }

    val envioCalc = resumen?.costoEnvio ?: (metodosEntrega.find { it.id == seleccionadoId }?.costoBase ?: 0)
    val subtotalCalc = resumen?.subtotal ?: subtotalReferencia
    val totalCalc = resumen?.total ?: (subtotalCalc + envioCalc)

    HorizontalDivider()
    Text("Subtotal: $$subtotalCalc")
    Text("Envío estimado: $$envioCalc")
    Text("Total estimado: $$totalCalc", fontWeight = FontWeight.Bold)

    Button(
        onClick = onSiguiente,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Continuar al pago")
    }
}

@Composable
private fun PasoPagoScreen(
    uiState: CheckoutUiState,
    onSelectPago: (Int) -> Unit,
    onConfirmarCompra: () -> Unit
) {
    val entregaObj = uiState.metodosEntrega.find { it.id == uiState.metodoEntregaId }
    val subtotal = uiState.resumen?.subtotal?.takeIf { it>0}?: uiState.subtotalReferencia
    val envio = uiState.resumen?.costoEnvio ?: (entregaObj?.costoBase ?: 0)
    val total = subtotal + envio

    Text("Método de pago", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    if (uiState.metodosPago.isEmpty()) {
        Text("No tienes métodos de pago guardados.", style = MaterialTheme.typography.bodyMedium)
    } else {
        uiState.metodosPago.forEach { pago ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = pago.id == uiState.metodoPagoId,
                    enabled = !pago.vencida,
                    onClick = { onSelectPago(pago.id) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${pago.alias} · ${pago.marca} •••• ${pago.ultimosCuatro}",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (pago.vencida) "Vencida" else "Titular: ${pago.titular}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    HorizontalDivider()
    Text("Subtotal: $$subtotal")
    Text("Envío: $$envio")
    Text("Total a pagar: $$total", fontWeight = FontWeight.Bold)

    Button(
        onClick = onConfirmarCompra,
        enabled = !uiState.isSubmitting && uiState.metodoPagoId != null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (uiState.isSubmitting) "Confirmando compra..." else "Confirmar compra · $$total")
    }
}

@Composable
private fun ConfirmacionPedidoContent(
    pedido: PedidoCreadoUi,
    onVerPedido: (Int) -> Unit,
    onVolverInicio: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                //check
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = "¡Bacán! Tu compra ya va camino a tu mesa",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Pedido #${pedido.numeroTexto.removePrefix("#")}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Te avisaremos por correo cuando tu pedido salga en camino.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider()

                // Detalle confirmado por POST /checkout
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Entrega estimada:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(8.dp))
                        Text(pedido.entregaTexto, fontWeight = FontWeight.Normal)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Dirección:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(8.dp))
                        Text(pedido.direccionTexto, fontWeight = FontWeight.Normal)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estado de pago:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(8.dp))
                        Text(pedido.metodoPagoTexto, fontWeight = FontWeight.Normal)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Total pagado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "$${pedido.totalTexto}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {onVerPedido(pedido.pedidoId)},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver mi pedido")
                }
                TextButton(onClick = onVolverInicio) {
                    Text("Volver al inicio")
                }
            }
        }
    }
}
