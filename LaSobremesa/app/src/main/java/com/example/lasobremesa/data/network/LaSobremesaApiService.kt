// LaSobremesa
//
package com.example.lasobremesa.data.network

import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.model.CreateCheckoutDto
import com.example.lasobremesa.data.model.CheckoutConfirmacionResponse
import com.example.lasobremesa.data.model.CreateSubscriptionRequestDto
import com.example.lasobremesa.data.model.LoginRequest
import com.example.lasobremesa.data.model.LoginResponseDto
import com.example.lasobremesa.data.model.OrderHistoryResponseDto
import com.example.lasobremesa.data.model.OrderItemDto
import com.example.lasobremesa.data.model.RecuperacionContrasenaResponse
import com.example.lasobremesa.data.model.RestablecerContrasenaDto
import com.example.lasobremesa.data.model.ResumenCheckoutDto
import com.example.lasobremesa.data.model.SolicitarRecuperacionContrasenaDto
import com.example.lasobremesa.data.model.UpdateSubscriptionRequestDto
import com.example.lasobremesa.data.model.UserSubscriptionResponseDto
import com.example.lasobremesa.data.network.Mapper.AddCartItemRequest
import com.example.lasobremesa.data.network.Mapper.AddressApiResponse
import com.example.lasobremesa.data.network.Mapper.CartItemResponseDto
import com.example.lasobremesa.data.network.Mapper.CartResponseDto
import com.example.lasobremesa.data.network.Mapper.CategoryApiResponse
import com.example.lasobremesa.data.network.Mapper.CreateUserRequestDto
import com.example.lasobremesa.data.network.Mapper.RegisterUserRequestDto
import com.example.lasobremesa.data.network.Mapper.Metodos_pagos
import com.example.lasobremesa.data.network.Mapper.PaginatedProductsApiResponse
import com.example.lasobremesa.data.network.Mapper.ProducerApiResponse
import com.example.lasobremesa.data.network.Mapper.ProductApiResponse
import com.example.lasobremesa.data.network.Mapper.ReviewApiResponse
import com.example.lasobremesa.data.network.Mapper.SubscriptionResponseDto
import com.example.lasobremesa.data.network.Mapper.UpdateUserRequestDto
import com.example.lasobremesa.data.network.Mapper.UserApiResponse
import com.example.lasobremesa.ui.state.CheckoutResumenUi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LaSobremesaApiService {
    // Esto se conecta directamente al endpoint de Swagger

    //PRODUCTOS
    @GET("productos")
    suspend fun obtenerProductos(): List<ProductApiResponse>

    @GET("productos")
    suspend fun obtenerProductosPaginados(
        @Query("pagina") pagina: Int? = null,
        @Query("limite") limite: Int? = null,
        @Query("orden") orden: String? = null,
        @Query("nombre") nombre: String? = null,
        @Query("categoriaId") categoriaId: Int? = null,
        @Query("proveedorId") proveedorId: Int? = null,
        @Query("precioMin") precioMin: Int? = null,
        @Query("precioMax") precioMax: Int? = null
    ): PaginatedProductsApiResponse

    @GET("productos")
    suspend fun obtenerProductosmasvendidos(
        @Query("orden") orden:String="ventas",
        @Query("limite") limite:Int = 5): PaginatedProductsApiResponse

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
    suspend fun actualizarCantidadProducto(
        @Path("itemId") itemId: Int,
        @Query("quantity") quantity: Int
    ): Response<Unit>

    @POST("carrito/items")
    suspend fun crearItemEnCarrito(
        @Body request: AddCartItemRequest
    ): Response<CartItemResponseDto>

    // DELETE /carrito/items/{usuarioId}/{itemId} - Eliminar item del carrito
    @DELETE("carrito/items/{usuarioId}/{itemId}")
    suspend fun eliminarItemPorUsuarioYItem(
        @Path("usuarioId") usuarioId: String,
        @Path("itemId") itemId: String
    ): Response<Unit>

    // DELETE /carrito/items/{usuarioId} - Eliminar todos los ítems del carrito de un usuario
    @DELETE("carrito/items/{usuarioId}")
    suspend fun eliminarTodosLosItemsDeUsuario(@Path("usuarioId") usuarioId: String): Response<Unit>

    // PEDIDOS
    @GET("pedidos/{pedidoId}/items")
    suspend fun ObtenerItemsPedido(
        @Path("pedidoId") pedidoId: Int
    ): List<OrderItemDto>

    @GET("historial-pedidos")
    suspend fun obtenerMiHistorialDePedidos()
    : OrderHistoryResponseDto

    // DIRECCIONES
    //GET DIRECCIONES ID
    @GET("direcciones/{id}")
    suspend fun obtenerDireccionPorId(
        @Path("id") id: Int
    ): Address

    @GET ("direcciones")
    suspend fun obtenerMisDirecciones(): List<AddressApiResponse>

   /* @POST("direcciones")
    suspend fun crearDirección(
        @Body request: CreateAddressRequest
    ): AddressApiResponse

    @PATCH("direcciones/{id}")
    suspend fun actualizarDireccion(
        @Path("id") id: Int,
        @Body request: UpdateAddressRequest
    ): AddressApiResponse */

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

    //
    // PATCH Actualizar mi perfil
    @PATCH ("usuarios/me")
    suspend fun actualizarMiPerfil(
        @Body request: UpdateUserRequestDto
    ): UserApiResponse

    //POST crear mi perfil
    @POST("registro")
    suspend fun crearMiPerfil(
        @Body request: CreateUserRequestDto
    ): UserApiResponse

    // METODO PAGO USUARIO
    // GET metodo pago por id
    @GET ("metodos-pago/{id}")
    suspend fun obtenerMetodopagoPorId(
        @Path("id") id: Int
    ): Metodos_pagos

    @GET ("metodos-pago")
    suspend fun obtenerMetodosPago(): List<Metodos_pagos>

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

   //MIS SUSCRIPCIONES
   @GET("usuarios/me/suscripcion")
   suspend fun obtenerMiSuscripcion(): UserSubscriptionResponseDto

    @POST("usuarios/me/suscripcion")
    suspend fun crearMiSuscripcion(
        @Body request: CreateSubscriptionRequestDto
    ): SubscriptionResponseDto

    @PATCH("usuarios/me/suscripcion")
    suspend fun actualizarMiSuscripcion(
        @Body request: UpdateSubscriptionRequestDto
    ): SubscriptionResponseDto

    @DELETE("usuarios/me/suscripcion")
    suspend fun cancelarMiSuscripcion(): Response<Unit>

   // RESENAS
   //GET
   @GET("resenas")
   suspend fun obtenerResenas(): List<ReviewApiResponse>

   @GET("resenas/{id}")
   suspend fun obtenerResenaPorId(
       @Path("id") id:String
   ): ReviewApiResponse

   //CHECKOUT
  @POST ("checkout/resumen")
   suspend fun obtenerResumenCheckout(
       @Body request: ResumenCheckoutDto,
       @Header("x-request-id") requestId: String? = null
   ): CheckoutResumenUi

   @POST ("checkout")
   suspend fun confirmarCheckout(
       @Body request: CreateCheckoutDto,
       @Header("x-request-id")requestId: String? = null
   ): CheckoutConfirmacionResponse

   //RECUPERACION DE CONTRASEÑA
   @POST("recuperaciones-contrasena")
   suspend fun solicitarRecuperacionContrasena(@Body request: SolicitarRecuperacionContrasenaDto):
           RecuperacionContrasenaResponse

   @PATCH("recuperaciones-contrasena")
   suspend fun restablecerContrasena(@Body request: RestablecerContrasenaDto):
           RecuperacionContrasenaResponse
}
