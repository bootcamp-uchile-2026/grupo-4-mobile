// LaSobremesa
// pantalla datos usuario
//
package com.example.lasobremesa.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lasobremesa.ui.viewmodel.PaymentUiState
import com.example.lasobremesa.ui.viewmodel.PaymentViewModel
import com.example.lasobremesa.ui.viewmodel.UserViewModel

@Composable
fun UserScreen(
    userViewModel: UserViewModel = viewModel(),
    paymentViewModel: PaymentViewModel = viewModel(),
    refreshTrigger: Int = 0,
    onNavigateToDataUser:() -> Unit = {}
) {
    // Observamos el estado del usuario proveniente del ViewModel (y por ende del repositorio)
    val user by userViewModel.userState.collectAsState()
    val addresses by userViewModel.addressState.collectAsState()
    val payUiState by paymentViewModel.payUiState.collectAsState()

    LaunchedEffect(refreshTrigger){
        if (refreshTrigger > 0) {
            userViewModel.loadUserData()
        }
    }
    // scroll por si el contenido excede el alto de la pantalla en dispositivos móviles
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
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
            //UserDataField(label = "RUT", value = currentUser.rut ?: "No registrado")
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

        if (addresses.isEmpty()){
            Text(
                text = "no hay direcciones registradas",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        } else {
            addresses.forEach {addressItem ->
                UserAddressItem(address = "${addressItem.street} ${addressItem.number}," +
                        " ${addressItem.commune}, ${addressItem.city}")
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
         when (val state = payUiState) {
            is PaymentUiState.Loading -> {
                CircularProgressIndicator()
            }
            is PaymentUiState.Success -> {
                state.paymentMethods.forEach { payment ->
                    UserPaymentItem(paymentText = "${payment.brand} terminada en ${payment.lastFour}")
                }
            }
            is PaymentUiState.Error -> {
                Text(
                    text = "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        Button(
            onClick = { /* TODO: Agregar método de pago */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Agregar método de pago")
        }
    }
}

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
fun UserAddressItem(address: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = address, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "Editar",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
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
      // Icono de tarjeta (puedes cambiarlo por un Painter si usas un recurso local)
          Icon(
              imageVector = Icons.Default.CreditCard,
              contentDescription = "Método de pago",
              tint = MaterialTheme.colorScheme.primary
          )
          Text(
              text = paymentText,
              style = MaterialTheme.typography.bodyMedium
          )
          // Botón "Editar" idéntico al de tu diseño
      TextButton(onClick = onEditClick) {
          Text(text = "Editar")
      }
   }
}
