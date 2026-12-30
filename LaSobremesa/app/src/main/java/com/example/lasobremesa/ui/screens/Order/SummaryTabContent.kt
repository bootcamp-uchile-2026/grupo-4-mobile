// LaSobremesa
// pantalla de acoount resumen con 2 ultimos pedidos
//
package com.example.lasobremesa.ui.screens.Order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.lasobremesa.ui.components.DashboardCard
import com.example.lasobremesa.ui.viewmodel.AccountUiState
import com.example.lasobremesa.ui.viewmodel.AccountViewModel
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionUiState


@Composable
fun SummaryTabContent(
    navController: NavHostController,
    state: AccountUiState,
    viewModel: AccountViewModel,
    subscriptionUiState: MySubscriptionUiState,
    onNavigate: (String) -> Unit
)
{
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        // Saludo
        Text(text = if (state.userName.isNotBlank()) "Hola, ${state.userName}" else "Hola",
            style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta de Suscripción Activa
        val subState = subscriptionUiState
        val tieneSuscripcion = subState.isAuthenticated && (subState.userSubscription !=null || subState.subscription !=null)
        DashboardCard(
            title= "SUSCRIPCIÓN",
            subtitle= if (tieneSuscripcion) "SUSCRIPCIÓN ACTIVA" else "SIN SUSCRIPCIÓN",
            buttonText = "Ver mi suscripción",
            onClick = { onNavigate("mi_suscripcion.route")}
        )

    // Grid de Accesos Rápidos simplificado
        val accesos = listOf(
            Triple("Pedidos", Icons.Default.Description, "pedidos"),
            Triple("Favoritos", Icons.Default.FavoriteBorder, "favoritos"),
            Triple("Direcciones", Icons.Default.LocationOn, "direcciones")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            accesos.forEach { (titulo, icono, _) ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                     colors = CardDefaults.cardColors(
                         containerColor = MaterialTheme.colorScheme.background,
                         contentColor = MaterialTheme.colorScheme.onBackground
                     ),
                        //.clickable { onNavigate(ruta) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = icono, contentDescription = titulo)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = titulo, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // --- LLAMAMOS A PEDIDOS RECIENTES ---
        OrdersSection(
            navController = navController,
            state = state,
            viewModel = viewModel,
            limitToTwo = true,
            onViewAllClick = { onNavigate("AllOrdersScreen") }
        )
    }
}
