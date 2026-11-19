// LaSobremesa
// estado interfaz catalogo de productos
//
package com.example.lasobremesa.ui.state

import com.example.lasobremesa.data.model.Category
import com.example.lasobremesa.data.model.Product

data class CatalogUiState(
    val selectedCategories: Set<String> = emptySet(),
    val selectedProducers: Set<String> = emptySet(),
    val allProducts: List<Product> = emptyList(),
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val nombresProveedores: Map<Int, String> = emptyMap(),
    val isLoading: Boolean = false
)
