// LaSobremesa
// vista de detalle producto
//
package com.example.lasobremesa.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.model.Producer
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

                    /* product = productRepository.getProductById(idInt)
                product?.producerId?.let {prodId ->
                    producer = producerRepository.obtenerProveedorPorId(prodId)
                }*/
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
    fun addToCart (product:Product, selectedQuantity: Int) {
        if (selectedQuantity <=0) return
        viewModelScope.launch {
            val cartItem = Cart_Item(
                itemId = product.id,
                itemName = product.name,
                //brand = "Proveedor ID: ${product.proveedorId}",
                //type = product.tipoConservacion,
                //deliveryInfo = product.descripcion,
                unitPrice = product.price.toInt(),
                quantity = selectedQuantity,
                subtotal = 0
               // imageRes = product.imagen
            )
            CartRepository.addToCart(cartItem, viewModelScope)
        }
    }
}
