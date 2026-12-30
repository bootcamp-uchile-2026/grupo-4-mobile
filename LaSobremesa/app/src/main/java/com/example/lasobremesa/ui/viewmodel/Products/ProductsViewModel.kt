//laSobremesa
// vista de catalogo de productos y proveedores
//
package com.example.lasobremesa.ui.viewmodel.Products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.CategoryRepository
import com.example.lasobremesa.data.repository.ProducerRepository
import com.example.lasobremesa.data.repository.ProductRepository
import com.example.lasobremesa.ui.state.CatalogUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    // Mapa de proveedores para la API (ID -> Nombre)
    private val _nombresProveedores = MutableStateFlow<Map<Int, String>>(emptyMap())
    val nombresProveedores: StateFlow<Map<Int, String>> = _nombresProveedores.asStateFlow()

    // de productores
    private val _producersById = MutableStateFlow<Map<Int, Producer>>(emptyMap())
    val producersById: StateFlow<Map<Int, Producer>> = _producersById.asStateFlow()

    private val productRepository = ProductRepository()
    private val categoryRepository = CategoryRepository()
    private val producerRepository = ProducerRepository(RetrofitClient.apiService)
    private var currentSearchQuery: String = ""

    init {
        viewModelScope.launch {
            try {
                // 1. Cargamos proveedores de la API
                val listaProveedores = producerRepository.obtenerProveedores()
                val mapaProveedores = listaProveedores.associate { it.id to it}
                val mapaNombres = listaProveedores.associate { it.id to it.name}

                _producersById.value = mapaProveedores
                _nombresProveedores.value = mapaNombres

                // 2. Cargamos los productos y categorias
                val listaProductos = productRepository.getProducts()
                val listaCategorias = categoryRepository.getCategories()

                _uiState.update { currentState ->
                    currentState.copy(
                        allProducts = listaProductos,
                        products = listaProductos,
                        categories = listaCategorias,
                        producersById = mapaProveedores,
                        nombresProveedores = mapaNombres,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(isLoading = false)
                }
            }
        }
    }
    //funcion para obtener proveedor
    fun getProducerById(producerId: Int): Producer? {
        return _producersById.value[producerId]
            //?: _uiState.value.producersById[producerId]
    }

    suspend fun loadProducerIfNeeded(producerId: Int): Producer? {
        getProducerById(producerId)?.let { return it }
        val fetched = producerRepository.obtenerProveedorPorId(producerId)
        if (fetched != null) {
            _producersById.update { it + (producerId to fetched) }
        }
        return fetched
    }

     fun setSearchQuery(query: String) {
        currentSearchQuery = query.trim()
        updateFilteredProducts(
           newCategories = _uiState.value.selectedCategories,
           newProducers = _uiState.value.selectedProducers
        )
     }

   fun clearSearchQuery() {
    setSearchQuery("")
   }

    fun onCategoryToggled(category: String) {
        val currentCategories: MutableSet<String> = _uiState.value.selectedCategories.toMutableSet()
        if (category == "Todos") {
            currentCategories.clear()
            currentCategories.add("Todos")
        } else {
            currentCategories.remove("Todos")
            if (currentCategories.contains(category)) {
                currentCategories.remove(category)
            } else {
                currentCategories.add(category)
            }
        }
        updateFilteredProducts(newCategories = currentCategories)
    }

    fun onProducerTriggered(producerId: String) {
        val currentProducers = _uiState.value.selectedProducers.toMutableSet()
        if (currentProducers.contains(producerId)) {
            currentProducers.remove(producerId)
        } else {
            currentProducers.add(producerId)
        }
        updateFilteredProducts(newProducers = currentProducers)
    }

    private fun updateFilteredProducts(
        newCategories: Set<String> = _uiState.value.selectedCategories,
        newProducers: Set<String> = _uiState.value.selectedProducers
    ) {
        val allProductsList = _uiState.value.allProducts
        val categoryMap = _uiState.value.categories.associate{it.name to it.id}

        val filtered = allProductsList.filter { product ->
            val matchesCategory = newCategories.isEmpty() ||
                    newCategories.contains("Todos") ||
                    newCategories.any {categoriaSeleccionada ->
                        val idCategoria = categoryMap[categoriaSeleccionada] ?: -1
                        product.categoriaId == idCategoria
                    }
            // Convertimos el ID del proveedor a String para compararlo con el filtro si es necesario
            val matchesProducer = newProducers.isEmpty() ||
                    newProducers.contains(product.producerId.toString())
            val matchesSearch = currentSearchQuery.isBlank() ||
                    product.name.contains(currentSearchQuery, ignoreCase = true)
            matchesCategory && matchesProducer && matchesSearch
        }
        _uiState.update { currentState ->
            currentState.copy(
                products = filtered,
                selectedCategories = newCategories,
                selectedProducers = newProducers
            )
        }
    }
}