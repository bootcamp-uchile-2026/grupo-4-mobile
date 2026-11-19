// LaSobremesa
// pantalla detalle producto
//
package com.example.lasobremesa.ui.screens.Product

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.lasobremesa.ui.viewmodel.ProductDetailViewModel
import androidx.compose.runtime.getValue
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel = viewModel(),
    navController: NavController,
) {

    //obtiene los datos desde el estado del ViewModel
    val productState by viewModel.product.collectAsState()
    val product = productState
    val producerState by viewModel.producer.collectAsState()
    val producer = producerState


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = product?.name ?: "Detalle del producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (product == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Producto no encontrado", style = MaterialTheme.typography.labelSmall)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Imagen principal del producto (según wireframe)
               /* val context = LocalContext.current
                val imageResId = context.resources.getIdentifier(
                    product.image, "drawable", context.packageName
                )*/

                AsyncImage(
                    model = product.fullImageUrl,
                    contentDescription = product?.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                // 2. Información del Productor (Nombre del productor
                /*Text(
                    text = "${producer?.name?.uppercase() ?: ""}" ,
                            //  • ${producer?.ubicacion ?: ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )*/

                // 3. Nombre del Producto
                Text(
                    text = product?.name ?: "cargando...",
                    style = MaterialTheme.typography.headlineSmall
                )

                // 4. Precio
                Text(
                    text = "$${product?.price ?: 0}",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Refrigerado • Entrega 2 - 3 días",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                // 5. Selector de cantidad y Botón "Agregar al carrito"
                val currentQuantity by viewModel.quantity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Control de cantidad
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ){
                        IconButton(onClick = { viewModel.updateQuantity(currentQuantity - 1) }) {
                            Text("-")
                        }
                        Text(
                            text = currentQuantity.toString(),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { viewModel.updateQuantity(currentQuantity + 1) }) {
                            Text("+")
                        }
                      }
                    // boton para ir carrito
                    Button(
                        onClick = {
                        viewModel.addToCart (product, currentQuantity)
                            navController.navigate("cart") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Agregar al carrito", style = MaterialTheme.typography.labelMedium)
                    }
                }

                HorizontalDivider()

                // 6. Descripción del producto
                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleMedium
                )
               Text(
                    text = product.description ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
