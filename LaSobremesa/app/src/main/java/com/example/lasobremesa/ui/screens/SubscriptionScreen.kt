// La Sobremesa
// pantalla subscripcion usuario
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.ui.viewmodel.AccountViewModel

@Composable
fun SubscriptionScreen(
    subscription: Subscription?,
    viewModel: AccountViewModel
) {
    val formattedPrice = subscription?.let { "$%,d".format(it.price).replace(',', '.') } ?: ""
    val isActive = subscription?.status?.uppercase() == "ACTIVA"
    val isPaused = subscription?.status?.uppercase() == "PAUSADA"

    if (subscription == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No hay información de suscripción disponible", color = Color(0xFF5A6562))
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // --- PLAN CONTRATADO ---
            Text(
                text = "Plan contratado",
                fontSize = 13.sp,
                color = Color(0xFF5A6562)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subscription.planName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A2421)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$formattedPrice/mes · ${subscription.productCount} productos",
                fontSize = 14.sp,
                color = Color(0xFF3E4A47)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Badge de estado
            Surface(
                color = Color(0xFFDCE6E3),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                color = if (isActive) Color(0xFF0E3B33) else Color(0xFFB00020),
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = subscription.status.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0E3B33)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- TARJETA: INFORMACIÓN DE TU SUSCRIPCIÓN ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color(0xFF9EB0AB),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "Información de tu suscripción",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A2421)
                )

                Spacer(modifier = Modifier.height(16.dp))

                SubscriptionDetailItem(
                    label = "Próxima entrega",
                    value = if (isPaused && subscription.pausedUntilText != null) subscription.pausedUntilText else subscription.nextDelivery
                )
                SubscriptionDetailItem(
                    label = "Próximo cobro",
                    value = subscription.pausedUntilText ?: subscription.nextDelivery
                    //nextBillingDate
                )
                SubscriptionDetailItem(
                    label = "Dirección de despacho",
                    value = subscription.shippingAddress
                )
                SubscriptionDetailItem(
                    label = "Método de pago",
                    value = subscription.paymentMethod,
                    isLast = true
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: TU KIT DE BIENVENIDA ---
            Text(
                text = "Tu kit de bienvenida",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A2421)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Indoor — En casa: Portavelas y Copas",
                fontSize = 13.sp,
                color = Color(0xFF5A6562)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subscription.welcomeKitStatus,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A2421)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- BOTONES DE ACCIÓN ---
            Button(
                onClick = { /* onManageClick */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E6858))
            ) {
                Text(
                    text = "Gestionar suscripción",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { viewModel.togglePauseSubscription() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF7B8E89))
            ) {
                Text(
                    text = if (isPaused) "Reactivar suscripción" else "Pausar suscripción",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1A2421)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { viewModel.cancelSubscription() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Cancelar suscripción",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2B3A36)
                )
            }
        }
    }
}

@Composable
private fun SubscriptionDetailItem(
    label: String,
    value: String,
    isLast: Boolean = false
) {
    Text(
        text = label,
        fontSize = 12.sp,
        color = Color(0xFF5A6562)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = value,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF1A2421)
    )
    if (!isLast) {
        Spacer(modifier = Modifier.height(14.dp))
    }
}

