package com.example.lasobremesa.data.repository

import android.util.Log
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.network.Mapper.AddCartItemRequest
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.session.SessionProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.mapNotNull

object CartRepository {

    private val _cartItems = MutableStateFlow<List<Cart_Item>>(emptyList())
    val cartItems: StateFlow<List<Cart_Item>> = _cartItems.asStateFlow()

    // Instancia de tu servicio de Retrofit
    private val apiService = RetrofitClient.apiService

    // =====================================
    // 1. GET: Obtener todos los ítems del carrito
    // =====================================
    fun fetchCartItems(preserveLocalIfEmpty: Boolean = false) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.obtenerCarrito()
                Log.d("CART_GET", "code=${response.code()} isSuccessful=${response.isSuccessful}")

                if (response.isSuccessful) {
                    val carritoDomain = response.body()?.toDomain()
                    val listaItems = carritoDomain?.items.orEmpty()
                    Log.d("CART_GET", "itemsCount=${listaItems.size} items=$listaItems")

                    // Reemplaza siempre por lo que devuelve el servidor (incluye lista vacía)
                    _cartItems.value = listaItems.toMutableList()
                } else {
                    val errorBody = response.errorBody()?.string().orEmpty()
                    Log.e("CART_GET", "error=$errorBody")

                    // Si la sesión expiró/no está autenticada, no finjas que hay carrito local
                    if (response.code() == 401) {
                        _cartItems.value = mutableListOf()
                    }
                }
            } catch (e: Exception) {
                Log.e("CART_GET", "exception=${e.message}", e)
            }
        }
    }

    // =====================================
    // 2. POST: Crear / Agregar un ítem en el carrito
    // =====================================
    fun addToCart(item: Cart_Item, scope: CoroutineScope) {
        // 1. Actualización local para respuesta inmediata en UI
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.itemId == item.itemId }

        val quantityToSend = if (existingIndex != -1) {
            val existingItem = currentList[existingIndex]
            val newQuantity = existingItem.cantidad + item.cantidad
            currentList[existingIndex] = existingItem.copy(
                cantidad = newQuantity,
                subtotal = existingItem.unitPrice * newQuantity
            )
            newQuantity
        } else {
            val newItem = item.copy(
                subtotal = item.unitPrice * item.cantidad
            )
            currentList.add(newItem)
            item.cantidad
        }

        _cartItems.value = currentList

        // 2. Request con solo los campos que pide POST /carrito/items
        val request = AddCartItemRequest(
            itemId = item.itemId,
            cantidad = quantityToSend
        )
        Log.d("POST", "antes de post carrito request=$request")

        // 3. Llamada a la API en segundo plano
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.crearItemEnCarrito(request)
                if (response.isSuccessful) {
                    Log.d("POST ok", "HTTP ${response.code()} body=${response.body()}")
                    fetchCartItems()
                } else {
                    Log.e("POST error", "error HTTP (${response.code()}): ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("POST catch", "exception: ${e.message}", e)
                e.printStackTrace()
            }
        }
    }

    // =====================================
    // 3. UPDATE: Actualizar cantidad de un producto
    // =====================================
    fun updateQuantity(itemId: Int, newQuantity: Int) {
        val safeQty = if (newQuantity <= 0) 0 else newQuantity

        // Guardamos la cantidad en memoria para que sobreviva al salir y volver a la pantalla

        val updatedList = _cartItems.value.mapNotNull { current ->
            if (current.itemId == itemId) {
                if (safeQty <= 0) null
                else current.copy(
                    cantidad = safeQty,
                    subtotal = current.unitPrice * safeQty
                )
            } else {
                current
            }
        }
        _cartItems.value = updatedList
    }

    // =====================================
    // 4. DELETE: Eliminar un ítem específico del carrito
    // =====================================
    fun removeItem(itemId: Int) {
        // Actualización local inmediata
        _cartItems.value = _cartItems.value.filterNot { it.itemId == itemId }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.eliminarProductoDelCarrito(itemId.toString())
                if (!response.isSuccessful) {
                    fetchCartItems()
                }
            } catch (e: Exception) {
                fetchCartItems()
            }
        }
    }

    fun refreshCartForActiveSession() {
        val sessionManager = SessionProvider.userSessionManager
        val hasToken = !sessionManager.token.isNullOrBlank()
        val hasUser = sessionManager.currentUserId != null

        if (hasToken || hasUser) {
            fetchCartItems()
        } else {
            _cartItems.value = emptyList()
        }
    }

    // =====================================
    // 5. DELETE: Vaciar todo el carrito
    // =====================================
    fun clearCart() {
        _cartItems.value = emptyList()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.vaciarCarrito()
                if (!response.isSuccessful) {
                    fetchCartItems()
                }
            } catch (e: Exception) {
                fetchCartItems()
            }
        }
    }
}

