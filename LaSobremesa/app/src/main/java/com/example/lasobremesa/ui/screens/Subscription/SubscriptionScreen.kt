// La Sobremesa
// pantalla subscripciones
//
package com.example.lasobremesa.ui.screens.Subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.ui.viewmodel.Subscriptions.SubscriptionViewModel
import java.text.NumberFormat
import java.util.Locale

private data class HowItWorksStep(
    val number: String,
    val title: String,
    val description: String
)

private val howItWorksSteps = listOf(
    HowItWorksStep(
        number = "01",
        title = "Elige tu opción",
        description = "Encuentra la sobremesa que más se parece a ti."
    ),
    HowItWorksStep(
        number = "02",
        title = "Recibe cada mes",
        description = "Una selección de productos artesanales llega directo a tu casa."
    ),
    HowItWorksStep(
        number = "03",
        title = "Descubre nuevos sabores",
        description = "Nosotros seleccionamos productos y productores para sorprenderte."
    ),
    HowItWorksStep(
        number = "04",
        title = "Comparte y disfruta",
        description = "Arma la mesa, invita a quien quieras y disfruta la sobremesa."
    )
)

@Composable
fun SubscriptionScreen(
    viewModel: SubscriptionViewModel,
    onSubscribeClick: (Subscription, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            HowItWorksSection(steps = howItWorksSteps)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Elige tu suscripción!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.errorMessage != null -> {
                        SubscriptionErrorCard(
                            message = uiState.errorMessage.orEmpty(),
                            onRetry = { viewModel.loadSubscriptions() }
                        )
                    }

                    uiState.subscriptions.isEmpty() -> {
                        Text(
                            text = "No hay suscripciones disponibles por el momento.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            uiState.subscriptions.forEach { subscription ->
                                SubscriptionOptionCard(
                                    subscription = subscription,
                                    onSubscribeClick = {val maxDeliveries = uiState.maxDeliveriesById[subscription.id]?:1
                                        onSubscribeClick(subscription, maxDeliveries) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HowItWorksSection(
    steps: List<HowItWorksStep>
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "¿Cómo funciona la suscripción?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        steps.forEachIndexed { index, step ->
            val isLast = index == steps.lastIndex
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = step.number,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (!isLast) {
                        VerticalDivider(
                            modifier = Modifier.height(36.dp),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.padding(bottom = if (isLast) 0.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionOptionCard(
    subscription: Subscription,
    onSubscribeClick: () -> Unit
) {
    val formattedPrice = formatClpPrice(subscription.price)
    val countLabel = "${subscription.productsId.size} PRODUCTOS AL MES"

    Card(
        modifier = Modifier.width(290.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subscription.planName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subscription.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$$formattedPrice / mes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onSubscribeClick,
                enabled = subscription.enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1F6E5A)
                )
            ) {
                Text(
                    text = if (subscription.enabled) "Suscribirme" else "No disponible"
                )
            }
        }
    }
}

@Composable
private fun SubscriptionErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

private fun formatClpPrice(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"))
    return formatter.format(amount)
}
