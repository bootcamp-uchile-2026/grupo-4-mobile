// LaSobremesa
// diseño de la pantalla principal con titulo y menu
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Menu
import com.example.lasobremesa.ui.screens.Order.OrderDetailScreen
import com.example.lasobremesa.ui.screens.Product.CatalogScreen
import com.example.lasobremesa.ui.screens.Product.ProductDetailScreen
import com.example.lasobremesa.ui.viewmodel.OrderDetailViewModel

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


    //define titulo segun ruta actual
    val currentTitle = when (currentRoute) {
        "home" -> "Inicio"
        "Products" -> "Productos"
        "search" -> "Busqueda"
        "My Account" -> "Mi Cuenta"
        "cart" -> "Carrito"
        "more" -> "Mas"
        else -> "LA SOBREMESA"
    }
    // menu hamburguesa
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(240.dp),
                drawerContainerColor = MaterialTheme.colorScheme.background,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                NavigationDrawerItem(
                    label = { Text("Perfil") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("profile")
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Configuración") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("settings")
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Configuración") },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("login") {
                            popUpTo(0) // Limpia el stack de navegación
                        }
                    },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión") },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) { // fin hamburguesa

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
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "abrir menu lateral"
                            )
                        }
                    },
                    actions = {
                        // logo
                        Image(
                            painter = painterResource(id = R.drawable.img_lasobremesa),
                            contentDescription = "LaSobremesa Logo",
                            modifier = Modifier
                                .size(75.dp)
                                .padding(end = 12.dp)
                        )
                        // buscar
                        IconButton(onClick = {
                            navController.navigate("search") {
                                launchSingleTop = true
                            }
                        }
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar")
                        }
                        // carrito
                        IconButton(onClick = {
                            navController.navigate("cart") {
                                launchSingleTop = true
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Carrito"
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
                        .wrapContentSize(Alignment.BottomEnd) // Lo alinea abajo a la derecha (ajusta según prefieras)
                        .offset(x = (-50).dp, y = (-10).dp)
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
                                navController.navigate("suscripcion_route") // Reemplaza con tu ruta real
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "Historia de productores",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        "Conoce a quienes hay detrás de cada producto",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            onClick = {
                                expandedMenu = false
                                navController.navigate("historia_route") // Reemplaza con tu ruta real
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
                                        "Tus productos guardados",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            onClick = {
                                expandedMenu = false
                                navController.navigate("favoritos_route") // Reemplaza con tu ruta real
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
                        onNavigateTo = { route -> navController.navigate(route) }
                    )
                }
                // muestra grilla de productos
                composable(BottomNavItem.Products.route) {
                    CatalogScreen(navController = navController)
                }
                //ruta detalle producto

                composable("search") {
                    SearchScreen(
                        onNavigateTo = { route ->
                            navController.navigate(route)
                        }, onLogout = {}
                    )
                }

                composable("cart") {
                    CartScreen(
                        onNavigateToCheckout = {
                            navController.navigate(BottomNavItem.Home.route)
                        }
                    )
                }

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

                // ruta detalle producto
                composable(
                    route = "ProductDetailScreen/{productId}"
                ) { backStackEntry ->
                    ProductDetailScreen(
                        navController = navController
                    )
                }

                composable(BottomNavItem.Account.route) {
                    AccountScreen(
                        navController = navController,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }
            } // fin navhost
        }
    }
}
