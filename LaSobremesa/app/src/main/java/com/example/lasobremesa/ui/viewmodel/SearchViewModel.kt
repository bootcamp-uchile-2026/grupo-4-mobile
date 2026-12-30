package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<Product> = emptyList(),
    val isLoading: Boolean = false
)

class SearchViewModel(
    private val productRepository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var allProducts: List<Product> = emptyList()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val loaded = runCatching { productRepository.getProducts() }
                .getOrDefault(emptyList())
            allProducts = loaded

            val currentQuery = _uiState.value.query
            _uiState.update {
                it.copy(
                    results = filterProducts(currentQuery),
                    isLoading = false
                )
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update {
            it.copy(
                query = newQuery,
                results = filterProducts(newQuery)
            )
        }
    }

    private fun filterProducts(query: String): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return allProducts.filter {
            it.name.contains(trimmed, ignoreCase = true)
        }
    }
}