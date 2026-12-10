// LaSobremesa
// pantalla home
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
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
import com.example.lasobremesa.ui.components.FooterInfoItem
import com.example.lasobremesa.ui.viewmodel.HomeViewModel
import com.example.lasobremesa.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.lasobremesa.ui.components.BenefitRowItem
import com.example.lasobremesa.ui.components.ProducerCard
import com.example.lasobremesa.ui.components.ProductCard
import com.example.lasobremesa.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    //uiState: HomeUiState,
    viewModel: HomeViewModel = viewModel(),
    onNavigateTo: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
            //horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //1. grilla 2x2 de beneficios
            // Contenedor principal que une el Banner y la barra de beneficios
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                // 1. CUADRO DE SUSCRIPCIÓN (Banner superior)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            // Degradado suave celeste/grisáceo como en tu diseño
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF83B1C9),
                                    Color(0xFFC2DBE7)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Suscripción",
                            fontSize = 13.sp,
                            color = Color(0xFF2B2B2B),
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Lo bueno se reeepite", // Nota: puedes cambiarlo a "repite" si fue error de tipeo en el diseño
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1E1E),
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Sabores artesanales para disfrutar cada mes.",
                            fontSize = 14.sp,
                            color = Color(0xFF333333)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Botón verde centrado
                        Button(
                            onClick = { /* TODO: Navegar a pantalla de suscripción */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF14532D) // Verde oscuro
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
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
                    Row(modifier = Modifier.fillMaxWidth()) {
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = state.gourmetBoxTitle,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.gourmetBoxDescription,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {},
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("CONOCER SUSCRIPCIÓN",style = MaterialTheme.typography.labelSmall )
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


