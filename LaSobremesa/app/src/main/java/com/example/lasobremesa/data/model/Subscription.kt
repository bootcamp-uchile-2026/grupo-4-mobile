// LaSobremesa
//  define estructura de subscripcion
//
package com.example.lasobremesa.data.model

import com.google.gson.annotations.SerializedName

data class Subscription(
    val id: String,
    val description: String,
    val planName: String,
    val price: Int,
    val productsId: List<Int> = emptyList(),
    val enabled: Boolean
)
//mi suscripcion
data class UserSubscriptionResponseDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("plan") val plan: SubscriptionPlanDto = SubscriptionPlanDto(),
    @SerializedName("estado") val status: String = "",
    @SerializedName("fechaInicio") val startDate: String = "",
    @SerializedName("pausaHasta") val pausedUntil: String? = null,
    @SerializedName("direccionId") val addressId: Int = 0,
    @SerializedName("metodoPagoId") val paymentMethodId: Int = 0,
    @SerializedName("estiloKit") val kitStyle: String = "",
    @SerializedName("regalos") val gifts: List<String> = emptyList(),
    @SerializedName("diasEntrega") val deliveryDays: List<Int> = emptyList(),
    @SerializedName("proximaEntrega") val nextdelivery: String? = null,
    @SerializedName("proximoCobro") val nextCharge: String? = null
)

data class SubscriptionPlanDto(
    @SerializedName("productosMes") val productsPerMonth: Int = 0,
    @SerializedName("regalosKit") val kitGifts: Int = 0,
    @SerializedName("maxEntregas") val maxDeliveries: Int = 0,
    @SerializedName("topeDespachoExtra") val extraShippingCap: Int = 0,
    @SerializedName("id") val id: Int = 0,
    @SerializedName("descripcion") val description: String = "",
    @SerializedName("nombre") val name: String = "",
    @SerializedName("precio") val price: Int = 0,
    @SerializedName("productosId") val productsId: List<Int> = emptyList(),
    @SerializedName("activa") val active: Boolean = false
)

data class CreateSubscriptionRequestDto(
    @SerializedName("planId") val planId: Int = 0,
    @SerializedName("direccionId") val addressId: Int = 0,
    @SerializedName("metodoPagoId") val paymentMethodId: Int = 0,
    @SerializedName("estiloKit") val kitStyle: String = "",
    @SerializedName("regalos") val gifts: List<String> = emptyList(),
    @SerializedName("diasEntrega") val deliveryDays: List<Int> = emptyList()
)
data class UpdateSubscriptionRequestDto(
    val planId: Int? = null,
    val addressId: Int? = null,
    val paymentMethodId: Int? = null,
    val kitStyle: String? = null,
    val gifts: List<String>? = null,
    val deliveryDays: List<Int>? = null,
    val status: String? = null,
    val pausedUntil: String? = null
)
