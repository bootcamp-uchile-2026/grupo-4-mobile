package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object CartRepository {

    private val _cartItems = MutableStateFlow<List<Cart_Item>>(emptyList())
    val cartItems: StateFlow<List<Cart_Item>> = _cartItems.asStateFlow()

    // Instancia de tu servicio de Retrofit
    private val apiService = RetrofitClient.apiService

    // ==========================================
    // 1. GET: Obtener todos los ítems del carrito
    // ==========================================
    fun fetchCartItems() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.obtenerItemsDelCarrito()
                if (response.isSuccessful && response.body() != null) {
                    val carritoDTO = response.body()!!
                    val listaItems = response.body()!!
                    _cartItems.value = listaItems
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ==========================================
    // 2. POST: Crear / Agregar un ítem en el carrito
    // ==========================================
    fun addToCart(item: Cart_Item, scope: CoroutineScope) {
        // Actualización local optimista para respuesta inmediata en UI
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.itemId == item.itemId }

        if (existingIndex != -1) {
            val existingItem = currentList[existingIndex]
            val newQuantity = existingItem.quantity + item.quantity
            currentList[existingIndex] = existingItem.copy(
                quantity = newQuantity,
                subtotal = existingItem.unitPrice * newQuantity
            )
        } else {
            val newItem = item.copy(
                subtotal = item.unitPrice * item.quantity
            )
            currentList.add(newItem)
        }
        _cartItems.value = currentList

        // Llamada a la API en segundo plano
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.crearItemEnCarrito(item) // Asegúrate que este sea el nombre en tu ApiService
                if (!response.isSuccessful) {
                    fetchCartItems() // Sincroniza si el servidor rechaza la petición
                }
            } catch (e: Exception) {
                e.printStackTrace()
                fetchCartItems()
            }
        }
    }
    fun setCartItems(items: List<Cart_Item>) {
        _cartItems.value = items
    }

    // ==========================================
    // 3. UPDATE: Actualizar cantidad de un producto
    // ==========================================
    fun updateQuantity(itemId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(itemId)
            return
        }

        _cartItems.value = _cartItems.value.map { item ->
            if (item.itemId == itemId)
                item.copy(
                    quantity = newQuantity,
                    subtotal = item.unitPrice * newQuantity)
            else item
        }

        // Si tienes un endpoint PATCH/PUT para actualizar cantidad, puedes llamarlo aquí igual que los demás
    }

    // ==========================================
    // 4. DELETE: Eliminar un ítem específico del carrito
    // ==========================================
    fun removeItem(itemId: Int) {
        // Actualización local inmediata
        _cartItems.value = _cartItems.value.filterNot { it.itemId == itemId }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Dependiendo de tu Swagger, puede requerir solo el itemId o usuarioId + itemId
                val response = apiService.eliminarProductoDelCarrito(itemId.toString())
                if (!response.isSuccessful) {
                    fetchCartItems()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                fetchCartItems()
            }
        }
    }

    // ==========================================
    // 5. DELETE: Vaciar todo el carrito
    // ==========================================
    fun clearCart() {
        _cartItems.value = emptyList()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.vaciarCarrito()
                if (!response.isSuccessful) {
                    fetchCartItems()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                fetchCartItems()
            }
        }
    }
}

