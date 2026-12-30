// LaSobremesa
// Define estructura deñ productor
//
package com.example.lasobremesa.data.model

data class Producer(
    val id: Int,
    val name: String,
    val description: String,
    val email: String,
    val phone: String,
    val origin: String,
    val commune: String,
    val region: String,
    val images: List<images_Item>
)
data class images_Item(
    val id: Int,
    val route: String,
    val isMain: Boolean
)