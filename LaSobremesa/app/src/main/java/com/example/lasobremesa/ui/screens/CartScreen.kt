// LaSobremesa
// pantalla de Carrito
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.ui.viewmodel.CartViewModel

@Composable
fun CartScreen(
    viewModel: CartViewModel = viewModel(),
    onNavigateToCheckout: () -> Unit = {},
    onNavigateToProducts: () -> Unit = {}
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.refreshCart()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Carrito de Compras",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Tu carrito está vacío. Inicia sesión para continuar", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cartItems, key = { it.itemId }) { item ->
                    val product = uiState.productsList.find {productItem ->
                        productItem.name.equals(item.itemName.trim(), ignoreCase = true)}
                    CartItemRow(
                        item = item,
                        product = product,
                        onQuantityChange = { newQty: Int ->
                            viewModel.updateQuantity(item.itemId, newQty)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val total = cartItems.sumOf { it.subtotal }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                border = BorderStroke(1.dp, Color.Black)

            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal:", style = MaterialTheme.typography.titleMedium)
                        Text("$${total}", style = MaterialTheme.typography.titleLarge)
                    }
                    Text("El envío se calcula en el checkout", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onNavigateToCheckout,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ir al checkout")
                    }
                    Button(
                        onClick = onNavigateToProducts,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continuar Compra")
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: Cart_Item,
    product: Product?,
    onQuantityChange: (Int) -> Unit
    ) {
          Card(
               modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, Color.Black),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = product?.fullImageUrl,
                        contentDescription = product?.name,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.itemName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$${item.unitPrice * item.cantidad}",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onQuantityChange(item.cantidad - 1) }) {
                            Text("-") }
                        Text(
                            text = "${item.cantidad}",
                            modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(onClick = { onQuantityChange(item.cantidad + 1) }) {
                            Text("+")
                        }
                    }
                }
    }
}