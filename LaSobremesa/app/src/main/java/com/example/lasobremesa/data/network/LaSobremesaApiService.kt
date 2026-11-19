package com.example.lasobremesa.data.network

import com.example.lasobremesa.data.model.Carrito
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Category
import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.network.Mapper.CategoryApiResponse
import com.example.lasobremesa.data.network.Mapper.Metodos_pagos
import com.example.lasobremesa.data.network.Mapper.ProducerApiResponse
import com.example.lasobremesa.data.network.Mapper.ProductApiResponse
import com.example.lasobremesa.data.network.Mapper.UserApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LaSobremesaApiService {
    // Esto se conecta directamente al endpoint GET /productos de tu Swagger

    //PRODUCTOS
    @GET("productos")
    suspend fun obtenerProductos(): List<ProductApiResponse>
    @GET("productos/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Int): ProductApiResponse

    //PRODUCTORES
    @GET("proveedores")
    suspend fun obtenerProveedores(): List<ProducerApiResponse>
    @GET("proveedores/{id}")
    suspend fun obtenerProveedorPorId(@Path("id") id: Int): ProducerApiResponse

    //CARRITO
    @GET("carrito")
    suspend fun obtenerCarrito(): Response<Carrito> // Reemplaza CarritoModel por tu clase de datos

    // DELETE /carrito - Vaciar carrito
    @DELETE("carrito")
    suspend fun vaciarCarrito(): Response<Unit>

    // DELETE /carrito/items/{itemId} - Eliminar producto del carrito
    @DELETE("carrito/items/{itemId}")
    suspend fun eliminarProductoDelCarrito(@Path("itemId") itemId: String): Response<Unit>

    // PUT carrito/item/ actualizar cantidad de producto
    @PUT("carrito/items/{itemId}")
    suspend fun actualizarCantidadProducto(@Path("itemId") itemId: Int,
                                           @Query("quantity") quantity: Int
    ): Response<Unit>

    //ITEM CARRITO
    // GET /carrito/items - Obtener items del carrito
    @GET("carrito/items")
    suspend fun obtenerItemsDelCarrito(): Response<List<Cart_Item>>

    // GET /carrito/items/{id} - Obtener item del carrito por ID
    @GET("carrito/items/{id}")
    suspend fun obtenerItemPorId(@Path("id") id: String): Response<Cart_Item>

    @POST("carrito/items")
    suspend fun crearItemEnCarrito(@Body item:Cart_Item): Response<Cart_Item>

    // DELETE /carrito/items/{usuarioId}/{itemId} - Eliminar item del carrito
    @DELETE("carrito/items/{usuarioId}/{itemId}")
    suspend fun eliminarItemPorUsuarioYItem(@Path("usuarioId") usuarioId: String,
           @Path("itemId") itemId: String): Response<Unit>

    // DELETE /carrito/items/{usuarioId} - Eliminar todos los ítems del carrito de un usuario
    @DELETE("carrito/items/{usuarioId}")
    suspend fun eliminarTodosLosItemsDeUsuario(@Path("usuarioId") usuarioId: String): Response<Unit>

    // PEDIDOS
    // GET /PEDIDOS/OBTENER PEDIDOS
    @GET("pedidos")
    suspend fun obtenerPedidos(): List<Order>

    // GET PEDIDOS POR ID
    @GET("pedidos/{id}")
    suspend fun ObtenerPedidoPorId(
        @Path("id") id: Int, ): Order

    // GET DETALLE PEDIDOS/ PEDIDO ID/ ITEMS
    @GET("pedidos/{pedidoId}/items")
    suspend fun ObtenerItemsPedido()

    // DIRECCIONES
    //GET DIRECCIONES ID
    @GET("direcciones/{id}")
    suspend fun obtenerDireccionPorId(
        @Path("id") id: Int
    ): Datos_despacho

    // USUARIO
   // GET usuario
    @GET ("Usuarios")
    suspend fun obtenerUsuarios()

   // GET usuario por id
    @GET ("Usuarios pod id")
    suspend fun obtenerUsuariosPorId(
       @Path("id") id: Int
    ): UserApiResponse

    // METODO PAGO USUARIO
    // GET metodo pago por id
    @GET ("metodos-pago/{id}")
    suspend fun obtenerMetodopagoPorId(
        @Path("id") id: Int
    ): Metodos_pagos

    // CATEGORIA PRODUCTOS
    // GET CAYEGORIA
    @GET ("categorias")
      suspend fun obtenerCategorias(): List<CategoryApiResponse>

}
