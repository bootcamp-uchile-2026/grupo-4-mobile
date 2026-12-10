package com.example.lasobremesa.data.network

import com.example.lasobremesa.data.model.Carrito
import com.example.lasobremesa.data.model.Cart_Item
import com.example.lasobremesa.data.model.Category
import com.example.lasobremesa.data.model.Datos_despacho
import com.example.lasobremesa.data.model.LoginRequest
import com.example.lasobremesa.data.model.LoginResponseDto
import com.example.lasobremesa.data.model.Order
import com.example.lasobremesa.data.network.Mapper.AddCartItemRequest
import com.example.lasobremesa.data.network.Mapper.CartItemResponseDto
import com.example.lasobremesa.data.network.Mapper.CartResponseDto
import com.example.lasobremesa.data.network.Mapper.CategoryApiResponse
import com.example.lasobremesa.data.network.Mapper.RegisterUserRequestDto
import com.example.lasobremesa.data.network.Mapper.Metodos_pagos
import com.example.lasobremesa.data.network.Mapper.OrderResponseDto
import com.example.lasobremesa.data.network.Mapper.ProducerApiResponse
import com.example.lasobremesa.data.network.Mapper.ProductApiResponse
import com.example.lasobremesa.data.network.Mapper.ReviewApiResponse
import com.example.lasobremesa.data.network.Mapper.SubscriptionResponseDto
import com.example.lasobremesa.data.network.Mapper.UpdateUserRequestDto
import com.example.lasobremesa.data.network.Mapper.UserApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LaSobremesaApiService {
    // Esto se conecta directamente al endpoint GET /productos de tu Swagger

    //PRODUCTOS
    @GET("productos")
    suspend fun obtenerProductos(): List<ProductApiResponse>

    @GET("productos/top-ventas")
    suspend fun obtenerProductosmasvendidos(): List<ProductApiResponse>

    @GET("productos/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Int): ProductApiResponse

    //PRODUCTORES
    @GET("proveedores")
    suspend fun obtenerProveedores(): List<ProducerApiResponse>
    @GET("proveedores/{id}")
    suspend fun obtenerProveedorPorId(@Path("id") id: Int): ProducerApiResponse

    //CARRITO
    @GET("carrito")
    suspend fun obtenerCarrito(): Response<CartResponseDto>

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

    @POST("carrito/items")
    suspend fun crearItemEnCarrito(@Body request: AddCartItemRequest
    ): Response <CartItemResponseDto>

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
    suspend fun obtenerPedidos(): List<OrderResponseDto>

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
    suspend fun obtenerUsuarios():List<UserApiResponse>

   // GET usuario por id
    @GET ("usuarios/{id}")
    suspend fun obtenerUsuariosPorId(
       @Path("id") id: Int
    ): UserApiResponse

    // POST autentificacion usuario
    @POST ("autenticacion/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponseDto>


    // POST registrar usuario
    @POST("registro")
    suspend fun registrarUsuario(
        @Body request: RegisterUserRequestDto
    ): UserApiResponse

    //
    @PATCH("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Int,
        @Body request: UpdateUserRequestDto
    ): UserApiResponse

    // PERFIL
    // GET mi perfil
    @GET ("usuarios/me")
    suspend fun obtenerMiPerfil(): UserApiResponse


    // METODO PAGO USUARIO
    // GET metodo pago por id
    @GET ("metodos-pago/{id}")
    suspend fun obtenerMetodopagoPorId(
        @Path("id") id: Int
    ): Metodos_pagos

    // CATEGORIA PRODUCTOS
    // GET CATEGORIA
    @GET ("categorias")
      suspend fun obtenerCategorias(): List<CategoryApiResponse>

   // SUSCRIPCION
   //GET
   @GET("suscripciones")
   suspend fun obtenerSuscripciones(): List<SubscriptionResponseDto>

   @GET("suscripciones/{id}")
   suspend fun obtenerSuscripcionPorId(
       @Path("id") id: String
   ): SubscriptionResponseDto

   // RESENAS
   //GET
   @GET("resenas")
   suspend fun obtenerResenas(): List<ReviewApiResponse>

   @GET("resenas/{id}")
   suspend fun obtenerResenaPorId(
       @Path("id") id:String
   ): ReviewApiResponse
}
