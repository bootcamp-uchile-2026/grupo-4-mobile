// la Sobremesa
// define kit y regalos de kit
//
package com.example.lasobremesa.data.model

data class KitGiftItem(
    val id: String,
    val name: String,
   // val imageRes: Int
)

val picnicItems = listOf(
    KitGiftItem("manta", "Manta"),
    KitGiftItem("tote", "Tote bag"),
    KitGiftItem("cooler", "Cooler"),
    KitGiftItem("vasos", "Pack vasos plásticos")
)

val casaItems = listOf(
    KitGiftItem("velas", "Porta velas colores"),
    KitGiftItem("descorchador", "Descorchador"),
    KitGiftItem("individuales", "Pack 4 individuales"),
    KitGiftItem("copas", "Pack 4 copas colores")
)