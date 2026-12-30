// LaSobremesa
// pantalla de cuenta
//
package com.example.lasobremesa.ui.screens.Account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.model.Payment
import com.example.lasobremesa.ui.screens.Order.AllOrdersScreen
import com.example.lasobremesa.ui.screens.Order.SummaryTabContent
import com.example.lasobremesa.ui.viewmodel.PaymentUiState
import com.example.lasobremesa.ui.viewmodel.PaymentViewModel
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionUiState
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionViewModel
import com.example.lasobremesa.ui.viewmodel.UserViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AccountScreen(
    navController: NavHostController,
    viewModel: AccountViewModel = viewModel(),
    mySubscriptionViewModel: MySubscriptionViewModel,
    userViewModel: UserViewModel,
    paymentViewModel: PaymentViewModel = viewModel(),
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val mySubUiState by mySubscriptionViewModel.uiState.collectAsState()
    val addresses by userViewModel.addressState.collectAsState()
    val payUiState by paymentViewModel.payUiState.collectAsState()
    val paymentMethods = (payUiState as? PaymentUiState.Success)?.paymentMethods.orEmpty()
    // Lista de pestañas que aparecen en tu diseño superior
    val tabs = listOf("Resumen", "Pedidos", "Suscripción", "Datos")
        //, "Favoritos")
    var showEditUserScreen by remember {mutableStateOf(false)}
    var refreshUserTrigger by remember { mutableIntStateOf(0)}

    LaunchedEffect(state.userId, viewModel.selectedTabIndex) {
        val userId = state.userId
        if (userId != null) {
            userViewModel.loadUserAddresses()
        }
        if (viewModel.selectedTabIndex == 2) {
            if (userId != null) {
                mySubscriptionViewModel.loadMySubscription()
            } else {
                mySubscriptionViewModel.setUserAddressesAndPayments(
                    addresses = emptyList(),
                    paymentMethods = emptyList()
                )
            }
        }
    }
    LaunchedEffect(state.userId, addresses, paymentMethods) {
        if (state.userId != null) {
            mySubscriptionViewModel.setUserAddressesAndPayments(
                addresses = addresses,
                paymentMethods = paymentMethods
            )
        } else {
            mySubscriptionViewModel.setUserAddressesAndPayments(
                addresses = emptyList(),
                paymentMethods = emptyList()
            )
        }
    }
    LaunchedEffect(Unit){ mySubscriptionViewModel.loadMySubscription()}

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
                SummaryTabContent(navController = navController, state = state, viewModel = viewModel,
                    subscriptionUiState = mySubUiState,
                    onNavigate = { route ->
                        if (route == "mi_suscripcion.route") {
                            viewModel.onTabSelected(2)
                            if (state.userId !=null){mySubscriptionViewModel.loadMySubscription()}
                        } else {
                            onNavigate(route)
                        }
                    })
            }
            1 -> {
                // PESTAÑA 1: PEDIDOS
                OrdersTabContent(navController = navController, viewModel = viewModel)
            }
            2 -> {
                // PESTAÑA 2: SUSCRIPCIÓN
                SubscriptionAccountTabContent(
                    uiState = mySubUiState,
                    onRetryLoad = { mySubscriptionViewModel.loadMySubscription() },
                    onManageSubscription = { },
                    onPauseSubscription = { },
                    onCancelSubscription = { },
                    onStartSubscription = { navController.navigate("suscripcion.route") }
                )
            }

            3 -> {
                // PESTAÑA 3: DATOS
                if (showEditUserScreen){
                    DataUserScreen(onNavigateBack = {
                        showEditUserScreen = false
                        refreshUserTrigger++
                        viewModel.obtenerUsuario()
                    }
                    )
                } else {
                    UserScreen(
                        refreshTrigger = refreshUserTrigger,
                        onNavigateToDataUser = { showEditUserScreen = true },
                        onLogoutSuccess = {
                            showEditUserScreen = false
                            refreshUserTrigger = 0
                            onNavigate("home")
                        }
                    )
            }
            }
            4 -> {
                // PESTAÑA 4: FAVORITOS
                //FavoritesTabContent()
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
fun SubscriptionAccountTabContent(
    uiState: MySubscriptionUiState,
    onRetryLoad: () -> Unit,
    onManageSubscription: () -> Unit,
    onPauseSubscription: () -> Unit,
    onCancelSubscription: () -> Unit,
    onStartSubscription: () -> Unit
) {
    val sub = uiState.userSubscription
    val scrollState = rememberScrollState()

    val cardContainerColor = MaterialTheme.colorScheme.background
    val cardBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            sub == null -> {
                Text(
                    text = uiState.errorMessage ?: "No tienes una suscripción activa.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onStartSubscription,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Contratar suscripción",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            else -> {
                val isPaused = sub.status.equals("pausada", ignoreCase = true) ||
                        sub.pausedUntil != null

                // cuadro 1: Plan contratado
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    border = cardBorder,
                    shape = cardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val planName = sub?.plan?.name?.takeIf {it.isNotBlank()}?: "Por confirmar"
                    val planPrice = sub?.plan?.price ?: 0
                    val productsPerMonth = sub?.plan?.productsPerMonth ?: 0

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Plan contratado",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = planName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        //precio plan  y cantidad de productos
                        val formattedPrice = if (planPrice > 0) {
                            val numberFormat = NumberFormat.getNumberInstance(Locale("es", "CL"))
                            "$${numberFormat.format(planPrice)} / mes"
                        } else { "Por confirmar" }

                        val productsCountText = if (productsPerMonth > 0) {
                            "$productsPerMonth productos"
                        } else { "Por confirmar" }

                        SubscriptionField(
                            label = "Precio del plan:",
                            value = formattedPrice,
                            isBoldValue = planPrice > 0
                        )
                        SubscriptionField(
                            label = "Cantidad de productos:",
                            value = productsCountText,
                            isBoldValue = productsPerMonth > 0
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isPaused) Color(0xFF424242) else Color(0xFF1B5E20)
                                    )
                            )
                            Text(
                                text = "Estado: ${sub.status.ifBlank { "Sin estado" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        sub.pausedUntil?.takeIf { it.isNotBlank() }?.let { until ->
                            Text("Pausada hasta: $until", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                // cuadro 2: Información de tu suscripción
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    border = cardBorder,
                    shape = cardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Información de tu suscripción",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val daysText = if (sub.deliveryDays.isEmpty()) {
                            "Por confirmar"
                        } else {
                            sub.deliveryDays.joinToString(", ") { "Día $it" }
                        }
                        val nextDeliveryValue = sub.nextdelivery?.ifBlank { null } ?: "Por confirmar"
                        val nextChargeValue = sub.nextCharge?.ifBlank { null } ?: "Por confirmar"

                        val addressValue = remember(uiState.addresses, sub.addressId){
                            resolveAddressText(uiState.addresses, sub.addressId) }
                        val paymentValue = remember(uiState.paymentMethods, sub.paymentMethodId){
                            resolvePaymentText(uiState.paymentMethods, sub.paymentMethodId) }

                        SubscriptionField(label = "Días de entrega:", value = daysText)
                        SubscriptionField(
                            label = "Próxima entrega:",
                            value = nextDeliveryValue,
                            isBoldValue = sub.nextdelivery?.isNotBlank() == true)
                        SubscriptionField(
                            label = "Próximo cobro:",
                            value = nextChargeValue,
                            isBoldValue = sub.nextCharge?.isNotBlank() == true)
                        //direccion
                        SubscriptionField(
                            label = "Dirección de Despacho:",
                            value = addressValue,
                            isBoldValue = sub.addressId !=0)
                        //falta metodo pago
                        SubscriptionField(
                            label = "Método de pago:",
                            value = paymentValue,
                            isBoldValue = sub.paymentMethodId != 0)
                    }
                }

                // cuadro 3: Kit, regalos
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    border = cardBorder,
                    shape = cardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Tu Kit de bienvenida",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Estilo de kit: ${sub.kitStyle.ifBlank { "Por confirmar" }}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        val giftsText = if (sub.gifts.isEmpty()) {
                            "Sin regalos registrados"
                        } else {
                            sub.gifts.joinToString(", ")
                        }
                        Text("Regalos: $giftsText", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Button(onClick = onManageSubscription, modifier = Modifier.fillMaxWidth()) {
                    Text("Gestionar suscripción")
                }
                OutlinedButton(onClick = onPauseSubscription, modifier = Modifier.fillMaxWidth()) {
                    Text("Pausar suscripción")
                }
                TextButton(onClick = onCancelSubscription, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar suscripción")
                }
            }
        }
    }
}
private fun resolveAddressText(
    addresses: List<Address>,
    addressId: Int
): String {
    if (addressId == 0) return "Por confirmar"
    val addr = addresses.firstOrNull { it.id == addressId } ?: return "Dirección #$addressId"

    val streetNumber = listOf(addr.street.trim(), addr.number.trim())
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val city = addr.city.trim().takeIf { it.isNotBlank() }

    return listOfNotNull(streetNumber.takeIf { it.isNotBlank() }, city)
        .joinToString(", ")
        .ifBlank { "Dirección #$addressId" }
}

private fun resolvePaymentText(
    payments: List<Payment>,
    paymentMethodId: Int
): String {
    if (paymentMethodId == 0) return "Por confirmar"
    val pm = payments.firstOrNull { it.id == paymentMethodId } ?: return "Tarjeta #$paymentMethodId"

    val lastFour = pm.lastFour.trim()
    return when {
        lastFour.isNotBlank() -> "Tarjeta terminada en $lastFour"
        pm.alias.isNotBlank() -> pm.alias.trim()
        else -> "Tarjeta #$paymentMethodId"
    }
}
@Composable
private fun SubscriptionField(
    label: String,
    value: String,
    isBoldValue: Boolean = true
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBoldValue) FontWeight.Bold else FontWeight.Normal
        )
    }
}
