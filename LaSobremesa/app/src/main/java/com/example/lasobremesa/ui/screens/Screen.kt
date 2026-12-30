// LaSobremesa
// diseño de la pantalla principal con titulo y menu
//
package com.example.lasobremesa.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lasobremesa.ui.components.BottomNavigationBar
import com.example.lasobremesa.ui.components.BottomNavItem
import com.example.lasobremesa.ui.viewmodel.MainViewModel
import com.example.lasobremesa.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.lasobremesa.data.model.CreateCheckoutDto
import com.example.lasobremesa.data.model.RestablecerContrasenaDto
import com.example.lasobremesa.data.model.SolicitarRecuperacionContrasenaDto
import com.example.lasobremesa.ui.viewmodel.CheckoutViewModel
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.CheckoutRepository
import com.example.lasobremesa.data.repository.ProducerRepository
import com.example.lasobremesa.data.repository.SuscripcionRepository
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.ui.screens.Account.AccountScreen
import com.example.lasobremesa.ui.screens.Account.DataUserScreen
import com.example.lasobremesa.ui.screens.Account.ForgotPasswordScreen
import com.example.lasobremesa.ui.screens.Account.LoginScreen
import com.example.lasobremesa.ui.screens.Account.ResetPasswordScreen
import com.example.lasobremesa.ui.screens.Order.AllOrdersScreen
import com.example.lasobremesa.ui.screens.Order.OrderDetailScreen
import com.example.lasobremesa.ui.screens.Product.CatalogScreen
import com.example.lasobremesa.ui.screens.Product.ProductDetailScreen
import com.example.lasobremesa.ui.screens.Subscription.MySubscriptionScreen
import com.example.lasobremesa.ui.screens.Subscription.SubscriptionDeliveryScreen
import com.example.lasobremesa.ui.screens.Subscription.SubscriptionPaymentScreen
import com.example.lasobremesa.ui.screens.Subscription.SubscriptionScreen
import com.example.lasobremesa.ui.state.CheckoutStep
import com.example.lasobremesa.ui.viewmodel.AccountViewModel
import com.example.lasobremesa.ui.viewmodel.LoginViewModel
import com.example.lasobremesa.ui.viewmodel.LoginViewModelFactory
import com.example.lasobremesa.ui.viewmodel.OrderDetailViewModel
import com.example.lasobremesa.ui.viewmodel.ProducersViewModel
import com.example.lasobremesa.ui.viewmodel.Subscriptions.SubscriptionViewModel
import com.example.lasobremesa.ui.viewmodel.CheckoutViewModelFactory
import com.example.lasobremesa.ui.viewmodel.PaymentUiState
import com.example.lasobremesa.ui.viewmodel.PaymentViewModel
import com.example.lasobremesa.ui.viewmodel.Products.ProductsViewModel
import com.example.lasobremesa.ui.viewmodel.SearchViewModel
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionViewModel
import com.example.lasobremesa.ui.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(mainViewModel: MainViewModel = viewModel()) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    var expandedMenu by remember { mutableStateOf(false) }
    //obtiene ruta Actual
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val productsViewModel: ProductsViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val userAddresses by userViewModel.addressState.collectAsState()
    //metodo pago
    val paymentViewModel: PaymentViewModel = viewModel()
    val payUiState by paymentViewModel.payUiState.collectAsState()
    //suscripcion
    val subscriptionRepository = remember { SuscripcionRepository(RetrofitClient.apiService) }
    val mySubscriptionViewModel: MySubscriptionViewModel = viewModel(
        key = "my_subscription_wizard_vm",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MySubscriptionViewModel(subscriptionRepository) as T
            }
        }
    )
    val mySubState by mySubscriptionViewModel.uiState.collectAsState()
    var selectedAddressLabel by remember { mutableStateOf<String?>(null) }

    //define titulo segun ruta actual
    val currentTitle = when (currentRoute) {
        "home" -> ""
        "Products" -> "Productos"
        "search" -> "Busqueda"
        "My Account" -> "Mi Cuenta"
        "cart" -> "Carrito"
        "more" -> "Mas"
        else -> "LA SOBREMESA"
    }
    Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = currentTitle,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Left,
                            style = MaterialTheme.typography.titleSmall
                        )
                    },
                    navigationIcon = {
                        // logo
                        Image(
                            painter = painterResource(id = R.drawable.img_lasobremesa),
                            contentDescription = "LaSobremesa Logo",
                            modifier = Modifier
                                .size(80.dp)
                                .padding(start = 8.dp)
                        )
                    },
                    actions = {
                        // micuenta
                        IconButton(onClick = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        }
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "MiCuenta")
                        }
                        // carrito
                        IconButton(onClick = {
                            navController.navigate("cart") { launchSingleTop = true }
                        }) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart, contentDescription = "Carrito"
                            )
                        }
                    },
                    // color topbar
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            // boton Mas de la bottombar a la derecha
            bottomBar = {
                BottomNavigationBar(
                    navController = navController,
                    onTabSelected = { item ->
                        if (item.route == "more") {
                            expandedMenu = true
                        } else {
                            navController.navigate(item.route)
                        }
                    })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(Alignment.BottomEnd)
                )
                {
                    // El menú que se despliega al presionarlo
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "Suscripcion",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        "Cajas mensuales con lo mejor de cada temporada",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            onClick = {
                                expandedMenu = false
                                navController.navigate("suscripcion.route") {
                                    launchSingleTop = true
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "Historia de productores",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "Conoce a quienes hay detrás de cada producto",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            onClick = {
                                expandedMenu = false
                                navController.navigate("historia_productores")
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "Favoritos",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        "Los productos más preferidos",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            onClick = {
                                expandedMenu = false
                                navController.navigate("favoritos_route")
                            })
                    }
                }
            }
    ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomNavItem.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomNavItem.Home.route) {
                    HomeScreen(
                        onNavigateTo = { route -> navController.navigate(route) },
                        onSearch = { query ->
                            val clean = query.trim()
                            if (clean.isNotEmpty()) {
                                navController.navigate("search?query=${android.net.Uri.encode(clean)}")
                            } else {
                                navController.navigate("search")
                            }
                        }
                    )
                }
                // muestra grilla de productos
                composable(BottomNavItem.Products.route) {
                    LaunchedEffect(Unit) { productsViewModel.clearSearchQuery() }
                    CatalogScreen(navController = navController, viewModel = productsViewModel)
                }
                //ruta busqueda
                composable(
                    route = "search?query={query}",
                    arguments = listOf(navArgument("query") { defaultValue = "" })
                ) { backStackEntry ->
                    val initialQuery = backStackEntry.arguments?.getString("query").orEmpty().trim()
                    val searchViewModel: SearchViewModel = viewModel()
                    val searchState by searchViewModel.uiState.collectAsState()

                    // Evita disparar la búsqueda inicial dos veces
                    var appliedInitialQuery by remember(backStackEntry.id) { mutableStateOf(false) }

                    LaunchedEffect(initialQuery, appliedInitialQuery) {
                        if (!appliedInitialQuery && initialQuery.isNotEmpty()) {
                            appliedInitialQuery = true
                            if (searchState.query != initialQuery) {
                                searchViewModel.onSearchQueryChange(initialQuery)
                            }
                        }
                    }

                    SearchScreen(
                        onNavigateTo = { route -> navController.navigate(route) },
                        onBackToHome = {
                            navController.navigate(BottomNavItem.Home.route) {
                                popUpTo(BottomNavItem.Home.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        query = searchState.query,
                        onQueryChange = { nuevoTexto ->
                            appliedInitialQuery = true
                            searchViewModel.onSearchQueryChange(nuevoTexto)
                        },
                        results = searchState.results,
                        isLoading = searchState.isLoading,
                        onProductClick = { product ->
                            navController.navigate("product/${product.id}")
                        }
                    )
                }
                // nueva ruta
                composable(
                    route = "catalog_search?query={query}",
                    arguments = listOf(
                        navArgument("query") {
                            type = NavType.StringType
                            defaultValue = ""
                            nullable = true
                        }
                    )
                ) { backStackEntry ->
                    val query = backStackEntry.arguments?.getString("query").orEmpty()
                    LaunchedEffect(query) {
                        productsViewModel.setSearchQuery(query)
                    }
                    CatalogScreen(
                        navController = navController,
                        viewModel = productsViewModel,
                        showCategoryFilters = false
                    )
                }

                composable("cart") {
                    CartScreen(
                        onNavigateToCheckout = {
                            navController.navigate("checkout")
                        },
                        onNavigateToProducts = {
                            navController.navigate(BottomNavItem.Products.route)
                        }
                    )
                }

                composable("checkout") {
                    val checkoutRepository = remember { CheckoutRepository() }
                    val checkoutViewModel: CheckoutViewModel = viewModel(
                        factory = CheckoutViewModelFactory(checkoutRepository)
                    )
                    val uiState by checkoutViewModel.uiState.collectAsState()

                    CheckoutScreen(
                        uiState = uiState,
                        onBack = {
                            when (uiState.pasoActual) {
                                CheckoutStep.DIRECCION -> navController.popBackStack()
                                CheckoutStep.ENTREGA -> checkoutViewModel.volverADireccion()
                                CheckoutStep.PAGO -> checkoutViewModel.volverAEntrega()
                            }
                        },
                        onSelectStep = { step ->
                            when (step) {
                                CheckoutStep.DIRECCION -> checkoutViewModel.volverADireccion()
                                CheckoutStep.ENTREGA -> checkoutViewModel.volverAEntrega()
                                CheckoutStep.PAGO -> checkoutViewModel.irAPasoPago()
                            }
                        },
                        onSelectDireccion = { id -> checkoutViewModel.seleccionarDireccion(id) },
                        onSelectEntrega = { entregaId -> checkoutViewModel.onSelectEntrega(entregaId) },
                        onSelectPago = { id -> checkoutViewModel.seleccionarMetodoPago(id) },
                        onConfirmarCompra = {
                            val direccionId =
                                uiState.direccionSeleccionadaId ?: return@CheckoutScreen
                            val metodoPagoId = uiState.metodoPagoId ?: return@CheckoutScreen
                            checkoutViewModel.confirmarPedido(
                                request = CreateCheckoutDto(
                                    direccionId = direccionId,
                                    metodoEntregaId = uiState.metodoEntregaId,
                                    metodoPagoId = metodoPagoId
                                )
                            )
                        },
                        onVerPedido = { pedidoId ->
                            if (pedidoId > 0) {
                                navController.navigate("OrderDetailScreen/$pedidoId")
                                { launchSingleTop = true }
                            }
                        },
                        onVolverInicio = { navController.popBackStack("home", inclusive = false) }
                    )
                }//fin composable checkout

                composable("OrderDetailScreen/{pedidoId}") { backStackEntry ->
                    val pedidoIdStr = backStackEntry.arguments?.getString("pedidoId")
                    val pedidoId = pedidoIdStr?.toIntOrNull() ?: 0
                    val viewModel: OrderDetailViewModel = viewModel()

                    LaunchedEffect(pedidoId) {
                        if (pedidoId != 0) {
                            viewModel.obtenerDetalle(pedidoId)
                        }
                    }
                    val pedido by viewModel.pedidoState.collectAsState()
                    pedido?.let { order ->
                        OrderDetailScreen(
                            pedido = order,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }

                composable("AllOrdersScreen") {
                    val accountViewModel: AccountViewModel = viewModel()
                    val state by accountViewModel.uiState.collectAsState()
                    AllOrdersScreen(
                        navController = navController,
                        state = state,
                        viewModel = accountViewModel,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
                // ruta detalle producto
                composable(
                    route = "ProductDetailScreen/{productId}"
                ) { backStackEntry ->
                    ProductDetailScreen(
                        navController = navController
                    )
                }
                // ruta micuenta
                composable(BottomNavItem.Account.route) {
                    val mySubRepository = remember { SuscripcionRepository(RetrofitClient.apiService) }
                    val mySubscriptionViewModel: MySubscriptionViewModel = viewModel {
                        MySubscriptionViewModel(mySubRepository)
                    }
                    AccountScreen(
                        navController = navController,
                        mySubscriptionViewModel = mySubscriptionViewModel,
                        userViewModel = userViewModel,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }
                //suscripcion
                composable("suscripcion.route") {
                    val repository = remember { SuscripcionRepository(RetrofitClient.apiService) }
                    val subscriptionViewModel: SubscriptionViewModel = viewModel {
                        SubscriptionViewModel(repository)
                    }
                    Column {
                        if (!mySubState.isAuthenticated && mySubState.errorMessage != null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDEA)),
                                border = BorderStroke(1.dp, Color(0xFFB3261E)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = mySubState.errorMessage!!,
                                    color = Color(0xFFB3261E),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        SubscriptionScreen(
                            viewModel = subscriptionViewModel,
                            onSubscribeClick = { subscription, maxDeliveries  ->
                                mySubscriptionViewModel.selectPlanForWizard(
                                    plan = subscription,
                                    maxDeliveries = maxDeliveries)
                                navController.navigate("subscription/delivery")
                            }
                        )
                    }
                }

                composable("subscription/delivery") {
                    val addresses by userViewModel.addressState.collectAsState()

                    LaunchedEffect(Unit){
                        userViewModel.loadUserAddresses()
                    }
                    SubscriptionDeliveryScreen(
                        uiState = mySubState,
                        addresses = addresses,
                        onBack = { navController.popBackStack() },
                        onSaveDelivery = { days, kitStyle, gifts, addressId, addressLabel ->
                            selectedAddressLabel = addressLabel
                            mySubscriptionViewModel.updateDeliveryConfig(
                                deliveryDays = days,
                                kitStyle = kitStyle,
                                gifts = gifts,
                                addressId = addressId
                            )
                        },
                        onNextToPayment = {
                            navController.navigate("subscription/payment")
                        }
                    )
                }

                composable("subscription/payment") {
                    LaunchedEffect(Unit){ paymentViewModel.loadPaymentMethods() }
                    LaunchedEffect(mySubState.createdSuccess) {
                        if (mySubState.createdSuccess) {
                            navController.navigate("mi_suscripcion.route") {
                                popUpTo("suscripcion.route") { inclusive = false } }
                        }
                    }
                    val paymentMethods = (payUiState as? PaymentUiState.Success)?.paymentMethods.orEmpty()
                    SubscriptionPaymentScreen(
                        uiState = mySubState,
                        paymentMethods = paymentMethods,
                        addressLabel = selectedAddressLabel,
                        onBackToDelivery = { navController.popBackStack() },
                        onSelectPaymentMethod = { methodId ->
                            mySubscriptionViewModel.updatePaymentMethod(methodId)
                        },
                        onConfirmSubscription = {
                            mySubscriptionViewModel.submitSubscription()
                        },
                        validationField = null, onBackToSelection ={
                            navController.popBackStack("suscripcion.route",inclusive=false)}
                    )
                }

                composable("mi_suscripcion.route") {
                    LaunchedEffect(Unit) {
                        mySubscriptionViewModel.loadMySubscription()
                    }
                    MySubscriptionScreen(
                        uiState = mySubState,
                        onBackToPayment = {
                            navController.navigate("suscripcion.route"){
                                popUpTo("suscripcion.route"){inclusive=false}
                                launchSingleTop = true }
                        },
                        onRetryLoad = {
                            mySubscriptionViewModel.loadMySubscription() },
                        onGoHome = {
                            navController.navigate(BottomNavItem.Account.route) {
                                popUpTo(BottomNavItem.Account.route) { inclusive = false }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }


                composable("historia_productores") {
                    val producerRepository = remember {
                        ProducerRepository(RetrofitClient.apiService)
                    }
                    val producersViewModel: ProducersViewModel = remember {
                        ProducersViewModel(producerRepository)
                    }
                    val uiState by producersViewModel.uiState.collectAsState()

                    ProducersScreen(
                        uiState = uiState,
                        onProducerClick = {}
                    )
                }
                composable("favoritos_route") {
                    FavoritesScreen(
                        onProductClick = {}
                    )
                }

                //ruta perfil
                composable("profile"){
                    val userRepository = remember {
                        UserRepository(RetrofitClient.apiService) }
                    val factory = remember(userRepository){
                        LoginViewModelFactory(userRepository) }
                    val loginViewModel: LoginViewModel = viewModel(factory = factory)
                    LoginScreen(
                        onLoginSuccess = {
                            navController.popBackStack() },
                        onNavigateToRegister = {
                            navController.navigate("register") {
                                launchSingleTop = true }
                        },
                        onNavigateToCreateAccount = {
                            navController.navigate("create_profile") {
                                launchSingleTop = true }
                        },
                        onNavigateToForgotPassword = {
                            navController.navigate("forgot_password") {
                                launchSingleTop = true } },
                        viewModel = loginViewModel
                    )
                }
                composable("create_profile") {
                    DataUserScreen(
                        userId = null,
                        isCreateMode = true,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                // olvido contraseña
                // Ruta: solicitar código (8.3)
                composable("forgot_password") {
                    val userRepository = remember { UserRepository(RetrofitClient.apiService) }
                    var email by remember { mutableStateOf("") }
                    var isLoading by remember { mutableStateOf(false) }
                    var errorMessage by remember { mutableStateOf<String?>(null) }
                    val scope = rememberCoroutineScope()

                    ForgotPasswordScreen(
                        email = email,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onEmailChange = {
                            email = it
                            errorMessage = null
                        },
                        onSendLinkClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    RetrofitClient.apiService.solicitarRecuperacionContrasena(
                                        SolicitarRecuperacionContrasenaDto(email = email.trim())
                                    )
                                    val encodedEmail = Uri.encode(email.trim())
                                    navController.navigate("reset_password/$encodedEmail") {
                                        launchSingleTop = true
                                    }
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "No se pudo enviar el código"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onBackClick = { navController.popBackStack() },
                        onBackToLoginClick = {
                            navController.popBackStack("profile", inclusive = false)
                        }
                    )
                }

// Ruta: reenviar / restablecer con código (8.4 + PATCH)
                composable(
                    route = "reset_password/{email}",
                    arguments = listOf(navArgument("email") { type = NavType.StringType })
                ) { backStackEntry ->
                    val email = Uri.decode(backStackEntry.arguments?.getString("email").orEmpty())
                    var code by remember { mutableStateOf("") }
                    var newPassword by remember { mutableStateOf("") }
                    var isResending by remember { mutableStateOf(false) }
                    var isResetting by remember { mutableStateOf(false) }
                    var statusMessage by remember { mutableStateOf<String?>(null) }
                    var errorMessage by remember { mutableStateOf<String?>(null) }
                    val scope = rememberCoroutineScope()

                    ResetPasswordScreen(
                        email = email,
                        code = code,
                        newPassword = newPassword,
                        isResending = isResending,
                        isResetting = isResetting,
                        statusMessage = statusMessage,
                        errorMessage = errorMessage,
                        onCodeChange = {
                            code = it
                            errorMessage = null
                        },
                        onNewPasswordChange = {
                            newPassword = it
                            errorMessage = null
                        },
                        onResendClick = {
                            scope.launch {
                                isResending = true
                                errorMessage = null
                                statusMessage = null
                                try {
                                    RetrofitClient.apiService.solicitarRecuperacionContrasena(
                                        SolicitarRecuperacionContrasenaDto(email = email)
                                    )
                                    statusMessage = "Código reenviado a $email"
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "No se pudo reenviar el código"
                                } finally {
                                    isResending = false
                                }
                            }
                        },
                        onResetPasswordClick = {
                            scope.launch {
                                isResetting = true
                                errorMessage = null
                                statusMessage = null
                                try {
                                    RetrofitClient.apiService.restablecerContrasena(
                                        RestablecerContrasenaDto(
                                            email = email,
                                            codigo = code.trim(),
                                            nuevaContrasena = newPassword
                                        )
                                    )
                                    navController.popBackStack("profile", inclusive = false)
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "No se pudo restablecer la contraseña"
                                } finally {
                                    isResetting = false
                                }
                            }
                        },
                        onBackToLoginClick = {
                            navController.popBackStack("profile", inclusive = false)
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            } // fin navhost
    }
}
