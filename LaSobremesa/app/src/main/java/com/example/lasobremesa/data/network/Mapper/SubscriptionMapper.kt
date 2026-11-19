package com.example.lasobremesa.data.network.Mapper

import com.example.lasobremesa.data.model.Subscription

data class SubscriptionApiResponse(
    val id: Int,
    val planName: String,
    val price: Int,
    val productCount: Int,
    val status: String, // "ACTIVA", "PAUSADA", "CANCELADA"
    val nextDelivery: String,
    val pausedUntilText: String?,
    val nextBillingDate: String?,
    val shippingAddress: String,
    val paymentMethod: String,
    val welcomeKitStatus: String
)

fun SubscriptionApiResponse.toDomain(): Subscription {
    val mappedStatus = when (status.uppercase()) {
        "ACTIVA" -> "ACTIVA"
        "PAUSADA" -> "PAUSADA"
        else -> "CANCELADA"
    }

    return Subscription(
        id = this.id,
        planName = this.planName,
        price = this.price,
        productCount = this.productCount,
        status = mappedStatus,
        nextDelivery = this.nextDelivery,
        pausedUntilText = this.pausedUntilText ?: "Pausada indefinidamente",
        nextBillingDate = this.nextBillingDate ?: "Sin cobro actual",
        shippingAddress = this.shippingAddress,
        paymentMethod = this.paymentMethod,
        welcomeKitStatus = this.welcomeKitStatus
    )
}
