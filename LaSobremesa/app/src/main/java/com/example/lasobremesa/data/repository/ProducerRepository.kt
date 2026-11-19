package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toDomain

class ProducerRepository (
    private val apiService: LaSobremesaApiService)
    {
        suspend fun obtenerProveedores(): List<Producer> {
            return try {
                val apiResponseList = apiService.obtenerProveedores()
                apiResponseList.map { it.toDomain() }
            } catch (e: Exception) {
                emptyList()
            }
        }

        suspend fun obtenerProveedorPorId(id: Int): Producer? {
            return try {
                val apiResponse = apiService.obtenerProveedorPorId(id)
                apiResponse?.toDomain()
            } catch (e: Exception) {
                null
            }
        }
}


  /*  fun getProducerById(id: String): Producer? {
        return producers.find { it.id == id }
    }
    fun getProducerNameById(id: String): String {
        val producer = getProducerById(id)
        return producer?.name ?: "Productor desconocido"
    }

}*/