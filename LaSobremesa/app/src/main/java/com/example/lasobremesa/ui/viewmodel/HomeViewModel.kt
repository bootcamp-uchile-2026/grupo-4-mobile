// LaSobremesa
// la vista del home
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.R
import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.ProducerRepository
import com.example.lasobremesa.data.repository.ProductRepository
import com.example.lasobremesa.data.model.Product as ApiProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Modelo de datos para las categorías de productos requeridas
data class Product(
    val id: String,
    val name: String,
    val imageRes: Int
)

data class HomeUiState(
    val categories: List<Product> = listOf(
        Product("1", "Lácteos", R.drawable.img_queso),
        Product("2", "Mermeladas", R.drawable.img_mermelada),
        Product("3", "Aceites", R.drawable.img_aceite),
        Product("4", "Vinos", R.drawable.img_vino)
    ),
//        Product("5", "Conservas", R.drawable.img_conservas)),
    val mainTitle: String = "Productos artesanales\ncon historia",
    val mainDescription: String = "Apoyamos a productores locales y llevamos lo mejor a tu mesa.",
    val gourmetBoxTitle: String = "CAJA GOURMET MENSUAL",
    val gourmetBoxDescription: String = "Una selección curada de productos artesanales, todos los meses en tu casa.",
    val gourmetBoxImageRes: Int = R.drawable.img_caja,
    val topProducts: List<ApiProduct> = emptyList(),
    val topRatedProducts: List<ApiProduct> = emptyList(),
    val isLoadingTopProducts:Boolean = false,
    val featuredProducers: List<Producer> = emptyList()
)

class HomeViewModel (
    private val productRepository: ProductRepository = ProductRepository(),
    private val producerRepository: ProducerRepository = ProducerRepository(RetrofitClient.apiService)
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadTopProducts()
           loadFeaturedProducers()}

    fun loadTopProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingTopProducts = true)
            val products: List<ApiProduct> = productRepository.getTopSellingProducts()
            val top6Rated: List<ApiProduct> = products
                .sortedByDescending { it.valoracion }
                .take(6)
            _uiState.value = _uiState.value.copy(
                topProducts = top6Rated,
                topRatedProducts = top6Rated,
                isLoadingTopProducts = false
            )
        }
    }

    fun loadFeaturedProducers(){
        viewModelScope.launch {
            val producers = producerRepository.obtenerProveedores()
            _uiState.value = _uiState.value.copy(
                featuredProducers = producers.take(6)
            )
        }
    }

    fun onCategoryClick(product: Product) {
        // Lógica al presionar una categoría
    }
}