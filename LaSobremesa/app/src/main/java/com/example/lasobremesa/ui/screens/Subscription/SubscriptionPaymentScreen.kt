//LaSobremesa
// paso dos para mi subscripcion
//
package com.example.lasobremesa.ui.screens.Subscription

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionUiState

@Composable
fun SubscriptionPaymentScreen(
    uiState: MySubscriptionUiState,
    paymentMethods: List<Payment>,
    addressLabel: String?,
    onBackToDelivery: () -> Unit,
    onSelectPaymentMethod: (Int) -> Unit,
    onConfirmSubscription: () -> Unit,
    validationField: String? = null,
    onBackToSelection: () -> Unit = onBackToDelivery
) {
    val defaultPaymentId =
        paymentMethods.firstOrNull {it.default}?.id ?: paymentMethods.firstOrNull()?.id

    var selectedMethod by remember(uiState.paymentMethodId, paymentMethods) {
        mutableStateOf(uiState.paymentMethodId ?: defaultPaymentId)
    }
    val planPrice = uiState.selectedPlan?.price ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        SubscriptionStepBanner(
            title = "Pago",
            stepLabel = "PASO 2 DE 2",
            currentStep = 2,
            onBack = onBackToDelivery,
            onSelectStep = { step -> if (step == 1) onBackToDelivery() },
            errorMessage = uiState.errorMessage
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F2EA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "Resumen de la suscripción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SummaryRow("Plan seleccionado", uiState.selectedPlan?.planName ?: "Sin plan")
                    SummaryRow("Kit seleccionado", uiState.kitStyle.ifBlank { "Estándar" })
                    SummaryRow(
                        "Entregas",
                        if (uiState.deliveryDays.isEmpty()) {
                            "Por definir"
                        } else {uiState.deliveryDays.joinToString(", ") { day ->
                            when (day){
                            5 -> "Primer viernes de cada mes"
                            25 -> "Ultimo viernes de cada mes"
                            else -> "Dia $day"}
                          }
                        }
                    )
                    SummaryRow(
                        "Dirección de despacho",
                        addressLabel ?: "Por definir"
                    )
                    SummaryRow(
                        "Regalos",
                        when (val gifts = uiState.gifts) {
                            null -> "Sin regalos extra"
                            is Collection<*> -> gifts.joinToString(", ").ifBlank { "Sin regalos extra" }
                            else -> gifts.toString().trim().ifBlank { "Sin regalos extra" }
                        }
                    )
                    SummaryRow("Beneficio incluido", "1 despacho gratis al mes")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Método de pago",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (paymentMethods.isEmpty()){
                Text(
                    text = "Agrega metodos de pago o inicia sesión",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                paymentMethods.forEach { payment ->
                    val label = "${payment.alias} ${payment.brand} ${payment.lastFour}"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedMethod = payment.id
                                onSelectPaymentMethod(payment.id)
                            }
                    ) {
                        RadioButton(
                            selected = selectedMethod == payment.id,
                            onClick = {
                                selectedMethod = payment.id
                                onSelectPaymentMethod(payment.id)
                            }
                        )
                        Text(text = label)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            SummaryRow("Cobro recurrente", "$$planPrice / mes")
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Total mensual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$$planPrice",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                enabled = !uiState.isSubmitting && uiState.selectedPlan != null,
                onClick = {
                    selectedMethod?.let {methodId -> onSelectPaymentMethod(methodId)}
                    onConfirmSubscription()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6E5A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text("Confirmar suscripción", fontWeight = FontWeight.SemiBold)
                }
            }

            TextButton(
                onClick = onBackToDelivery,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver", color = Color(0xFF3B2415))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, color = Color(0xFF6B5B4E), style = MaterialTheme.typography.bodyMedium)
        Text(text = value, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
    }
}
