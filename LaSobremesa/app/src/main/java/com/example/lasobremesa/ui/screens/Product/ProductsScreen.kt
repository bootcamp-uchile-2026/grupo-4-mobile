// La Sobremesa
// pantalla de productos
//
package com.example.lasobremesa.ui.screens.Product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.lasobremesa.ui.viewmodel.Products.ProductsViewModel
import com.example.lasobremesa.ui.components.ProductCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    navController: NavController,
    viewModel: ProductsViewModel = viewModel(),
    showCategoryFilters: Boolean = true) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // menu horizontal de categorias
            if (showCategoryFilters){
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // boton todos
                item {
                    val isAllSelected =
                        state.selectedCategories.isEmpty() || state.selectedCategories.contains("Todos")
                    FilterChip(
                        selected = isAllSelected,
                        onClick = { viewModel.onCategoryToggled("Todos") },
                        label = {
                            Text(
                                text = "Todos",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
                // categorias de la API
                items(state.categories) { category ->
                    val isSelected = state.selectedCategories.contains(category.name)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onCategoryToggled(category.name) },
                        label = {
                            Text(text = category.name, style = MaterialTheme.typography.labelLarge)
                        }
                    )
                }
            }
        }
               // Grilla de Productos que ya tienes
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.products) { Product ->
                    val nombreProductor = state.nombresProveedores[Product.producerId]
                            ?: state.producersById[Product.producerId]?.name
                            ?: "Cargando proveedor..."
                    ProductCard(
                        Producto = Product,
                        producerName = nombreProductor,
                        onClick = { productId ->
                            val idString = productId.toString()
                            if (idString.isNotBlank()) {
                                navController.navigate("ProductDetailScreen/$idString")
                            }
                        }
                    )
                }
            }
        }
    }
}

