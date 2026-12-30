// LaSobremesa
// analiza si tiene o no pedidos el usuario
//
package com.example.lasobremesa.ui.screens.Order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.lasobremesa.ui.viewmodel.AccountUiState
import com.example.lasobremesa.ui.viewmodel.AccountViewModel

@Composable
fun AllOrdersScreen(
    navController: NavHostController,
    state: AccountUiState,
    viewModel: AccountViewModel,
    onNavigate: (String) -> Unit
) {  // valido lista vacia
    if (state.pedidos.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        )
        { Text(text = "No tienes pedidos registrados o falta iniciar sesion.", color = Color.Gray) }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // SI HAY PEDIDOS ---
            OrdersSection(
                navController = navController, state = state, viewModel = viewModel,
                limitToTwo = false
            )
        }
    }
}


