//laSobremesa
// pantalla de mi subscripción
//
package com.example.lasobremesa.ui.screens.Subscription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionUiState

@Composable
fun MySubscriptionScreen(
    uiState: MySubscriptionUiState,
    onBackToPayment: () -> Unit,
    onRetryLoad: () -> Unit,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 24.dp)
    ) {
        SubscriptionStepBanner(
            title = if (uiState.createdSuccess) "¡Qué buena idea tuviste al suscribirte!" else "Mi suscripción",
            stepLabel = null,
            currentStep = 3,
            onBack = onBackToPayment,
            onSelectStep = { step -> if (step == 2) onBackToPayment() },
            errorMessage = uiState.errorMessage
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            val current = uiState.subscription
            if (current != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F2EA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text("Plan: ${current.planName}", fontWeight = FontWeight.Bold)
                        Text("Estado: ${if (current.enabled) "Activa" else "No disponible"}")
                        Text("Total mensual: $${current.price}")
                        if (current.description.isNotBlank()) {
                            Text("Detalle: ${current.description}")
                        }
                        Text(
                            "Días de entrega: ${
                                if (uiState.deliveryDays.isEmpty()) "Por confirmar"
                                else uiState.deliveryDays.joinToString { "Día $it" }
                            }"
                        )
                        if (uiState.kitStyle.isNotBlank()) {
                            Text("Kit: ${uiState.kitStyle}")
                        }
                        if (uiState.gifts.isNotEmpty()) {
                            Text("Regalos: ${uiState.gifts.joinToString(", ")}")
                        }
                        Text("Beneficio: 1 despacho gratis")
                    }
                }
            } else {
                Text(
                    text = if (!uiState.isAuthenticated) {
                        "No estás conectado. Inicia sesión en tu perfil y reintenta sin salir del flujo."
                    } else {
                        "Aún no tienes una suscripción activa."
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetryLoad,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6E5A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Ver mi suscripción", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onGoHome,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Volver al inicio", color = Color(0xFF3B2415))
            }
        }
    }
}
