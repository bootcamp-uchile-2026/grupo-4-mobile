// LaSobremesa
// pantalla detalle producto
//
package com.example.lasobremesa.ui.screens.Product

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.ReviewRepository
import com.example.lasobremesa.ui.screens.ReviewScreen
import com.example.lasobremesa.ui.viewmodel.Products.ProductDetailViewModel
import com.example.lasobremesa.ui.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel = viewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val productState by viewModel.product.collectAsState()
    val product = productState
    val producerState by viewModel.producer.collectAsState()
    val producer = producerState
    val currentQuantity by viewModel.quantity
    val sinStock = (product?.stock ?:0) <=0

    var isFavorite by remember { mutableStateOf(false) }
    // lista de imagenes de producto
    val productImages: List<String> = remember(product) {
        val ordered = product?.images.orEmpty().sortedByDescending { it.esPrincipal }
        val urls = ordered.mapNotNull { img ->
            RetrofitClient.buildImageUrl(img.ruta)
        }
        if (urls.isNotEmpty()) urls.distinct()
        else listOfNotNull(product?.fullImageUrl).distinct()
    }

    var selectedImageUrl by remember(product?.id, productImages) {
        mutableStateOf(productImages.firstOrNull())
    }

    val activeImageUrl = selectedImageUrl ?: product?.fullImageUrl

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = product?.name ?: "Detalle del producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val currentProduct = product!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Imagen principal del producto
                AsyncImage(
                    model = activeImageUrl,
                    contentDescription = currentProduct.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                // Galería de miniaturas del producto debajo de la imagen principal
                if (productImages.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(productImages) { imageUrl ->
                            val isSelected = imageUrl == activeImageUrl
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Miniatura de ${currentProduct.name}",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedImageUrl = imageUrl },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                // 2. Nombre del productor + iconos de descarga y corazón (favorito)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = producer?.name ?: "Productor",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append(currentProduct.name)
                                    producer?.name?.let { append(" - $it") }
                                    append(" ($${currentProduct.price})")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(
                                    Intent.createChooser(
                                        sendIntent,
                                        "Descargar / Compartir producto"
                                    )
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Descargar"
                            )
                        }

                        IconButton(onClick = { isFavorite = !isFavorite }) {
                            Icon(
                                imageVector = if (isFavorite) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.FavoriteBorder
                                },
                                contentDescription = "Favorito",
                                tint = if (isFavorite) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                // 3. Nombre del producto
                Text(
                    text = currentProduct.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                val maxStock = currentProduct.stock
                val sinStock = maxStock <=0

                // 4. Estrellas de reseña + reseñas
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // reseñas
                    val starsCount = currentProduct.valoration
                    Row {
                        repeat(5) { index ->
                            Icon(
                                imageVector = if (index < starsCount) {
                                    Icons.Filled.Star
                                } else {
                                    Icons.Outlined.StarBorder
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "Reseña",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // 4.5 indicador de stock
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (!sinStock) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = if (!sinStock) "En stock" else "Sin stock",
                        tint = if (!sinStock) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (!sinStock) "Stock disponible: $maxStock unidades" else "Sin stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!sinStock) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // 5. Precio + tipo de conservación del producto
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "$${currentProduct.price}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Reemplaza "Refrigerado" por el campo de conservación de `currentProduct` si ya existe
                    val conservationType = currentProduct.tipoConservacion
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AcUnit,
                            contentDescription = "Tipo de conservación",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = conservationType,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider()

                // 6. Selector de cantidad y botón "Agregar al carrito"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (!sinStock && currentQuantity > 1) {
                                    viewModel.updateQuantity(currentQuantity - 1)
                                }
                            }, enabled = !sinStock && currentQuantity > 1
                        ) {
                            Text("-")
                        }
                        Text(
                            text = currentQuantity.toString(),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = {
                            if (!sinStock && currentQuantity < maxStock) {
                                viewModel.updateQuantity(currentQuantity + 1)
                            }
                        }, enabled = !sinStock && currentQuantity < maxStock){
                            Text("+")
                        }
                    }

                    Button(
                        onClick = {
                            if (sinStock){
                                Toast.makeText(context, "No hay stock", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addToCart(currentProduct, currentQuantity)
                                navController.navigate("cart")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sinStock) Color.Gray else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Agregar al carrito",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                HorizontalDivider()

                // 7. Descripción del producto
                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = currentProduct.description ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // 8. Información adicional (todo visible al hacer scroll)
                Text(
                    text = "Ingredientes",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = currentProduct.ingredients.ifBlank { "Sin información de ingredientes." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Valor nutricional",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = currentProduct.valorNutricional.ifBlank { "Sin información nutricional disponible." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Conservación",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = currentProduct.tipoConservacion.ifBlank { "Mantener refrigerado." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                //las reseñas
                val reviewViewModel = remember {
                    ReviewViewModel(ReviewRepository(RetrofitClient.apiService))
                }
                var reviewsExpanded by remember {mutableStateOf(false) }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                    .fillMaxWidth()
                    .clickable { reviewsExpanded = !reviewsExpanded }
                    .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reseñas",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(
                        imageVector = if (reviewsExpanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if (reviewsExpanded) "Ocultar reseñas" else "Mostrar reseñas"
                    )
                }
                Text(
                        text = "Valoración promedio: ${currentProduct.valoration} / 5.0 estrellas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedVisibility(visible = reviewsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            ReviewScreen(
                                productId = currentProduct.id,
                                viewModel = reviewViewModel
                            )
                        }
                    }
                }
            }
        }
    }

