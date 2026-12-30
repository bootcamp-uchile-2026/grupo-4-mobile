//laSobremesa
// vista detalle de productos
//
package com.example.lasobremesa.ui.viewmodel.Products

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.CartRepository
import com.example.lasobremesa.data.repository.ProducerRepository
import com.example.lasobremesa.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel (
    private val savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val producerRepository: ProducerRepository
) : ViewModel() {
    //constructor
    constructor(savedStateHandle: SavedStateHandle) : this (
        savedStateHandle,
        ProductRepository(),
        ProducerRepository(RetrofitClient.apiService)
    )
    private val productId: String? = savedStateHandle["productId"]
    private val _product = MutableStateFlow<Product?>(null)
    val product: StateFlow<Product?> = _product
    private val _producer = MutableStateFlow<Producer?>(null)
    val producer: StateFlow<Producer?> = _producer

    init {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            val idInt = productId?.toIntOrNull()
            if (idInt != null) {
                val resultado = productRepository.getProductById(idInt)
                _product.value = resultado

                resultado?.producerId?.let { prodId ->
                    _producer.value = producerRepository.obtenerProveedorPorId(prodId)
                }
            }
        }
    }

    //estado local para la cantidad de producto especifico
    private val _quantity = mutableStateOf(0)
    val quantity: State<Int> = _quantity

    //funciones para actualizar la cantidad de ese viewmodel
    fun updateQuantity(newQuantity: Int){
        if (newQuantity >=0){
            _quantity.value = newQuantity
        }
    }
    fun addToCart (product: Product, selectedQuantity: Int) {
        if (selectedQuantity <=0) return
        viewModelScope.launch {
            val cartItem = Cart_Item(
                itemId = product.id,
                itemName = product.name,
                unitPrice = product.price.toInt(),
                cantidad = selectedQuantity,
                subtotal = product.price.toInt() * selectedQuantity,
                stockDisponible = product.stock,
                disponible = product.available
            )
            CartRepository.addToCart(cartItem, viewModelScope)
        }
    }
}