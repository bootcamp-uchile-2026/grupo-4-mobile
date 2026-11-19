// LaSobremesa
// susbscripcion  NO DEFINIDA EN MODELO DATOS  YO LA CREE
//
package com.example.lasobremesa.data.model

data class Subscription(  // revisar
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
