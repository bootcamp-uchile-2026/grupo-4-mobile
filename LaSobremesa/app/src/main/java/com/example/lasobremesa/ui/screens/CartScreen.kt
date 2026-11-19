// LaSobremesa
// pantalla de Carrito
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onNavigateToCheckout: () -> Unit = {}
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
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
                Text("Tu carrito está vacío", style = MaterialTheme.typography.bodyLarge)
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total:", style = MaterialTheme.typography.titleMedium)
                        Text("$${total}", style = MaterialTheme.typography.titleLarge)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onNavigateToCheckout,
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
               modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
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
                        // Text(text = item.brand, style = MaterialTheme.typography.bodySmall)
                        Text(
                           // text = "$${item.subtotal}",
                            text = "$${item.unitPrice * item.quantity}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onQuantityChange(item.quantity - 1) }) {
                            Text("-")
                        }
                        Text(
                            text = "${item.quantity}",
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = { onQuantityChange(item.quantity + 1) }) {
                            Text("+")
                        }
                    }
                }
    }
}