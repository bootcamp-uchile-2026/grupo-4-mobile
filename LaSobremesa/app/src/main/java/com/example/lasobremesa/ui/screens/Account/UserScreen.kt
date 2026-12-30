// LaSobremesa
// pantalla datos usuario
//
package com.example.lasobremesa.ui.screens.Account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.ui.viewmodel.PaymentUiState
import com.example.lasobremesa.ui.viewmodel.PaymentViewModel
import com.example.lasobremesa.ui.viewmodel.UserViewModel

@Composable
fun UserScreen(
    userViewModel: UserViewModel = viewModel(),
    paymentViewModel: PaymentViewModel = viewModel(),
    refreshTrigger: Int = 0,
    onNavigateToDataUser:() -> Unit = {},
    onEditAddress: (Address) -> Unit = {},
    onLogoutSuccess: () -> Unit = {}
) {
    // Observamos el estado del usuario proveniente del ViewModel (y por ende del repositorio)
    val user by userViewModel.userState.collectAsState()
    val addresses by userViewModel.addressState.collectAsState()
    val payUiState by paymentViewModel.payUiState.collectAsState()

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            userViewModel.loadUserData()
        }
    }
    // scroll por si el contenido excede el alto de la pantalla en dispositivos móviles
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mis datos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "DATOS PERSONALES",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        // Si el usuario ya está cargado, mostramos sus datos reales del repositorio
        user?.let { currentUser ->
            UserDataField(label = "Nombre", value = "${currentUser.name} ${currentUser.surname}")
            UserDataField(label = "Email", value = currentUser.email)
            UserDataField(label = "Teléfono", value = currentUser.phone)
            UserDataField(label = "RUT", value = currentUser.rut)
            UserDataField(label = "Fecha de nacimiento", value = currentUser.birthdate)
        }

        Button(
            onClick = onNavigateToDataUser,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Editar datos")
        }

        Spacer(modifier = Modifier.height(8.dp))

        //UserAddress
        Text(
            text = "DIRECCIONES DE ENTREGA",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        if (addresses.isEmpty()) {
            Text(
                text = "no hay direcciones registradas",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        } else {
            addresses.forEach { addressItem ->
                val formattedAddress =
                    "${addressItem.street} ${addressItem.number}, ${addressItem.commune}, ${addressItem.city}"
                UserAddressItem(
                    address = formattedAddress,
                    onEditClick = { onEditAddress(addressItem) })
            }
        }

        Button(
            onClick = { /* TODO: Agregar dirección */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Agregar dirección")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // usermetodospago
        Text(
            text = "MÉTODOS DE PAGO",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))
        when (val state = payUiState) {
            is PaymentUiState.Loading -> {
                CircularProgressIndicator()
            }

            is PaymentUiState.Success -> {
                if (state.paymentMethods.isEmpty()) {
                    Text(
                        text = "Aún no tienes métodos de pago registrados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                } else {
                    state.paymentMethods.forEach { payment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${payment.brand} terminada en ${payment.lastFour}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = payment.alias,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                            // Aquí puedes poner "Editar" o "Predeterminada" si lo necesitas luego
                            TextButton(onClick = {}
                            ) { Text(text = "Editar") }
                        }
                    }
                }
            }
            is PaymentUiState.Error -> {
                val isSessionOrEmpty = state.message.contains("401", ignoreCase = true) ||
                        state.message.contains("403", ignoreCase = true) ||
                        state.message.contains("Unauthorized", ignoreCase = true) ||
                        state.message.contains("Forbidden", ignoreCase = true)

                Text(
                    text = if (isSessionOrEmpty) {
                        "No hay medios de pago registrados."
                    } else {
                        "No se pudieron cargar los métodos de pago."
                    },
                    color = if (isSessionOrEmpty) Color.Gray else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }// cierra when
        Spacer(modifier = Modifier.height(12.dp))
      Button(
        onClick = { /* TODO: Agregar método de pago */ },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("+ Agregar método de pago")
    }
    Spacer(modifier = Modifier.height(16.dp))

    // boton cerrar sesion
    var showLogoutDialog by remember { mutableStateOf(false) }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

    OutlinedButton(
        onClick = { showLogoutDialog = true },
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )
    ) {
        Text("Cerrar sesión")
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión en La Sobremesa?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        userViewModel.logout()
                        onLogoutSuccess()
                    }
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
    } // final column
}//fun userscreen


// Componentes reutilizables para mantener ordenado el código de la UI
@Composable
fun UserDataField(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Divider(modifier = Modifier.padding(top = 4.dp), color = Color.LightGray)
    }
}

@Composable
private fun UserAddressItem(address: String, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = address,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        TextButton(onClick = onEditClick) {
            Text(
                text = "Editar",
                maxLines = 1,
                softWrap = false
            )
        }
    }
    @Composable
    fun UserPaymentItem(
        paymentText: String,
        onEditClick: () -> Unit = {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Default.CreditCard,
                contentDescription = "Método de pago",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = paymentText,
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onEditClick) {
                Text(text = "Editar")
            }
        }
    }
}
