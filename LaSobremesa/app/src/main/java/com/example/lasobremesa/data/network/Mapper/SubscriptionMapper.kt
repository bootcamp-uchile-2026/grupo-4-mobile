// la Sobremesa
//
package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.model.SubscriptionPlanDto
import com.example.lasobremesa.data.model.UserSubscriptionResponseDto

data class SubscriptionResponseDto(
    val id: String? = null,
    val descripcion: String? = null,
    val nombre: String? = null,
    val precio: Int? = null,
    val productosId: List<Int>? = null,
    val activa: Boolean? = null,
    val maxEntregas: Int? = null
)

// API -> App
fun SubscriptionResponseDto.toDomain(): Subscription {
    return Subscription(
        id = this.id.orEmpty(),
        description = this.descripcion.orEmpty(),
        planName = this.nombre.orEmpty(),
        price = this.precio ?: 0,
        productsId = this.productosId.orEmpty(),
        enabled = this.activa ?: false
    )
}

// App -> API
fun Subscription.toApiDto(): SubscriptionResponseDto {
    return SubscriptionResponseDto(
        id = this.id,
        descripcion = this.description,
        nombre = this.planName,
        precio = this.price,
        productosId = this.productsId,
        activa = this.enabled
    )
}
data class UserSubscriptionDomain(
    val id: Int,
    val plan: SubscriptionPlanDomain,
    val status: String,
    val startDate: String,
    val pausedUntil: String?,
    val addressId: Int,
    val paymentMethodId: Int,
    val kitStyle: String,
    val gifts: List<String>,
    val deliveryDays: List<Int>,
    val nextDelivery: String?,
    val nextCharge: String?
)

data class SubscriptionPlanDomain(
    val productsPerMonth: Int,
    val kitGifts: Int,
    val maxDeliveries: Int,
    val extraShippingCap: Int,
    val id: Int,
    val description: String,
    val name: String,
    val price: Int,
    val productsId: List<Int>,
    val active: Boolean
)

fun SubscriptionPlanDto.toDomain(): SubscriptionPlanDomain =
    SubscriptionPlanDomain(
        productsPerMonth = productsPerMonth,
        kitGifts = kitGifts,
        maxDeliveries = maxDeliveries,
        extraShippingCap = extraShippingCap,
        id = id,
        description = description,
        name = name,
        price = price,
        productsId = productsId,
        active = active
    )

fun UserSubscriptionResponseDto.toDomain(): UserSubscriptionDomain =
    UserSubscriptionDomain(
        id = id,
        plan = plan.toDomain(),
        status = status,
        startDate = startDate,
        pausedUntil = pausedUntil,
        addressId = addressId,
        paymentMethodId = paymentMethodId,
        kitStyle = kitStyle,
        gifts = gifts,
        deliveryDays = deliveryDays,
        nextDelivery = nextdelivery,
        nextCharge = nextCharge
    )

fun UserSubscriptionResponseDto.toLegacySubscription(): Subscription =
    Subscription(
        id = id.toString(),
        description = plan.description,
        planName = plan.name,
        price = plan.price,
        productsId = plan.productsId,
        enabled = status.equals("activa", ignoreCase = true)
    )


