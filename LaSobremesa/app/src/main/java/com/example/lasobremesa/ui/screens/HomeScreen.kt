// LaSobremesa
// pantalla home
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lasobremesa.ui.components.CategoryCard
import com.example.lasobremesa.ui.viewmodel.HomeViewModel
import com.example.lasobremesa.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.lasobremesa.ui.components.BenefitRowItem
import com.example.lasobremesa.ui.components.ProducerCard
import com.example.lasobremesa.ui.components.ProductCard
import com.lasobremesa.ui.theme.Green300
import com.lasobremesa.ui.theme.Green400

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onNavigateTo: (String) -> Unit = {},
    onSearch: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            //0. barra de busqueda
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onSearch("") }
            ) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar"
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Buscar productos, categorías...",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }


            //1. grilla 2x2 de beneficios
            // Contenedor principal que une el Banner y la barra de beneficios
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                // 1. CUADRO DE SUSCRIPCIÓN (Banner superior)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                       // .padding(horizontal = 16.dp)
                        .background(color = Green300,
                                    shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Suscripción",
                            fontSize = 13.sp,
                            //color = Color(0xFF2B2B2B),
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Lo bueno se reeepite",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Sabores artesanales para disfrutar cada mes.",
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Botón verde centrado
                        Button(
                            onClick = { /* TODO: Navegar a pantalla de suscripción */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green400 // Verde clarito
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Descubre más",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Indicadores de carrusel (los 3 puntitos abajo a la izquierda)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Punto activo (alargado)
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1E1E1E))
                            )
                            // Puntos inactivos
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4A4A4A).copy(alpha = 0.6f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4A4A4A).copy(alpha = 0.6f))
                            )
                        }
                    }
                }

                // 2. GRILLA 2x2 DE BENEFICIOS (Con tus íconos ya existentes, alineados en fila)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F6)) // Fondo gris muy claro debajo del banner
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BenefitRowItem(
                            icon = Icons.Outlined.Eco,
                            text = "Ingredientes reales",
                            modifier = Modifier.weight(1f)
                        )
                        BenefitRowItem(
                            icon = Icons.Outlined.Storefront,
                            text = "Productores locales",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BenefitRowItem(
                            icon = Icons.Outlined.LocalShipping,
                            text = "Envío cuidadoso",
                            modifier = Modifier.weight(1f)
                        )
                        BenefitRowItem(
                            icon = Icons.Outlined.Lock,
                            text = "Pago seguro",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // 2. Sección Categorías (5 productos)
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Categorías principales",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E1E1E),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.categories.forEach { category ->
                        CategoryCard(
                            product = category,
                            onClick = { viewModel.onCategoryClick(category) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

           Spacer(modifier = Modifier.height(24.dp))

            //3. Categorias
            Text(
                style = MaterialTheme.typography.titleLarge,
                text = state.mainTitle,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                style = MaterialTheme.typography.bodyMedium,
                text = state.mainDescription,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

               // boton ver productos
                Button(
                    onClick = { onNavigateTo("products") },
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("VER PRODUCTOS", style = MaterialTheme.typography.labelSmall
                        )
                }
                Spacer(modifier = Modifier.height(32.dp))
            // imagen de productos
            Image(
                painter = painterResource(id = R.drawable.prods),
                contentDescription = "Imagen de productos destacados",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(32.dp))

            // iconos inferiores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ){}

                Spacer(modifier = Modifier.height(24.dp))

            val topProducts = state.topProducts
            Text(text = "Productos destacados",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){
                items(state.topRatedProducts, key = {product -> "rated_${product.id}"} ){ product ->
                    ProductCard(
                       Producto = product,
                        producerName = "",
                        onClick = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(text = "Productores destacados",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){  items(
                    items = state.featuredProducers,
                    key = { producer -> "producer_${producer.id}"}
                ){ producer ->
                 //producerCard componenete tarjeta
                   ProducerCard(
                      producer = producer,
                      onClick = {},
                      modifier = Modifier.width(170.dp),
                      showStory = false

                   )
               }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Sección Caja Gourmet Mensual
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Green300),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = state.gourmetBoxTitle,
                            style = MaterialTheme.typography.titleSmall, color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.gourmetBoxDescription,
                            style = MaterialTheme.typography.bodyLarge, color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {},
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("QUIERO SABER MAS",style = MaterialTheme.typography.labelSmall, color = Color.White )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Image(
                        painter = painterResource(id = R.drawable.img_caja),
                        contentDescription = "Caja Gourmet",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                 }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


