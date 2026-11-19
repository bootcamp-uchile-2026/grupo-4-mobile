package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.network.LaSobremesaApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SubscriptionRepository (
    private val apiService: LaSobremesaApiService? = null
){
    // Sin conexión a API por ahora: todo opera con datos mock locales
    suspend fun getSubscriptionDetails(): Result<Subscription> {
        return withContext(Dispatchers.IO) {
            // Datos ficticios mapeados exactamente a tu data class Subscription
            val fakeSubscription = Subscription(
                id = 1,
                planName = "La mismísima sobremesa",
                price = 49990,
                productCount = 8,
                status = "ACTIVA", // "ACTIVA", "PAUSADA", "CANCELADA"
                nextDelivery = "Viernes 5 de septiembre de 2026",
                pausedUntilText = null, // o un texto si estuviera pausada
                nextBillingDate = "24 de septiembre de 2026",
                shippingAddress = "Av. El Bosque 123, Santiago",
                paymentMethod = "Tarjeta terminada en 4242",
                welcomeKitStatus = "En preparación"
            )
            Result.success(fakeSubscription)
        }
    }
}