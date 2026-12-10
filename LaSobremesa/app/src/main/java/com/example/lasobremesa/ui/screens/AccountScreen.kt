// LaSobremesa
// pantalla de cuenta
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lasobremesa.ui.components.ScreenContainer
import com.example.lasobremesa.ui.viewmodel.AccountViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.ui.screens.Order.AllOrdersScreen
import com.example.lasobremesa.ui.screens.Order.SummaryTabContent
import com.example.lasobremesa.ui.viewmodel.SubscriptionViewModel

@Composable
fun AccountScreen(
    navController: NavHostController,
    viewModel: AccountViewModel = viewModel(),
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Lista de pestañas que aparecen en tu diseño superior
    val tabs = listOf("Resumen", "Pedidos", "Suscripción", "Datos")
        //, "Favoritos")
    var showEditUserScreen by remember {mutableStateOf(false)}
    var refreshUserTrigger by remember { mutableIntStateOf(0)}

    ScreenContainer {
         // --- MENÚ DE PESTAÑAS HORIZONTAL ---
        ScrollableTabRow(
            selectedTabIndex = viewModel.selectedTabIndex,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = viewModel.selectedTabIndex == index,
                    onClick = { viewModel.updateSelectedIndex(index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- CONTENIDO DINÁMICO SEGÚN LA PESTAÑA SELECCIONADA ---
        when (viewModel.selectedTabIndex) {
            0 -> {
                // PESTAÑA 0: RESUMEN (Todo tu contenido original)
                SummaryTabContent(navController = navController, state = state, viewModel = viewModel, onNavigate = onNavigate)
            }
            1 -> {
                // PESTAÑA 1: PEDIDOS
                OrdersTabContent(navController = navController, viewModel = viewModel)
            }
            2 -> {
                // PESTAÑA 2: SUSCRIPCIÓN
                 /*SubscriptionTabContent(
                    subscription = state.subscription,
                    subscriptionViewModel = subscriptionViewModel,
                    onSubscribeClick = { _ -> }
                )*/
                Text(
                    text = "Aun no tienes una suscripcion asociada a tu cuenta.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            3 -> {
                // PESTAÑA 3: DATOS
                if (showEditUserScreen){
                    DataUserScreen(onNavigateBack = {
                        showEditUserScreen = false
                        refreshUserTrigger++}
                    )
                } else {
                UserScreen(
                    refreshTrigger = refreshUserTrigger,
                    onNavigateToDataUser = {showEditUserScreen = true})
            }
            }
            4 -> {
                // PESTAÑA 4: FAVORITOS
                FavoritesTabContent()
            }
        }
    }
}

/**
 * Contenido exclusivo de la pestaña "Resumen" (Tus tarjetas y accesos rápidos originales).
 */
// ---------------------------------------------------------
// PANTALLAS COMPLEMENTARIAS PARA LAS OTRAS PESTAÑAS
// ---------------------------------------------------------

@Composable
fun OrdersTabContent(navController: NavHostController, viewModel: AccountViewModel)  {
    val state by viewModel.uiState.collectAsState()

    AllOrdersScreen(
        navController = navController,
         state = state,
         viewModel = viewModel,
         onNavigate = { }
    )
}

@Composable
fun SubscriptionTabContent(
    subscription: Subscription?,
    subscriptionViewModel: SubscriptionViewModel,
    onSubscribeClick: (Subscription) -> Unit = {}
){
    SubscriptionScreen(
       viewModel = subscriptionViewModel,
       onSubscribeClick = onSubscribeClick
    )
}

@Composable
fun DataTabContent() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Tus datos personales y de cuenta", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun FavoritesTabContent() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Tus productos favoritos guardados", style = MaterialTheme.typography.bodyLarge)
    }
}