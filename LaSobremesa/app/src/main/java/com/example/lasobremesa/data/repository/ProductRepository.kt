package com.example.lasobremesa.data.repository

import android.util.Log
import com.example.lasobremesa.data.model.Product
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.RetrofitClient
import kotlin.collections.emptyList

class ProductRepository {
    private val apiService : LaSobremesaApiService= RetrofitClient.apiService
        suspend fun getProducts(): List<Product> {
        return try {
            val apiResponseList = apiService.obtenerProductos()
            apiResponseList.map { it.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    // 2. Si necesitas buscar un producto específico por ID desde la API
    suspend fun getProductById(id: Int): Product? {
        return try {
            val apiResponse = apiService.obtenerProductoPorId(id)
            apiResponse.toDomain()
        } catch (e: Exception) {
            e.printStackTrace()
            println("ERROR_API: ${e.message}")
            null
        }
    }
    //3. productos top ventas
    suspend fun getTopSellingProducts(limit: Int = 5): List<Product> {
        return try {
            val response = apiService.obtenerProductosPaginados(
                pagina = 1,
                limite = limit,
                orden = "ventas"
            )
            val productosDto = response.productos
            Log.d("top", productosDto.map { "${it.nombre}: ${it.valoracion}" }.toString())
            productosDto.map { it.toDomain() }
        } catch (e: Exception) {
            e.printStackTrace()
            println("ERROR_API: ${e.message}")
            emptyList()
        }
    }


    suspend fun getTopRatedProducts(limit: Int = 5): Result<List<Product>> {
        return try {
            val response = apiService.obtenerProductosPaginados(
                pagina = 1,
                limite = limit,
                orden = "valoracion"
            )
            val products = response.productos.map { productDto ->
                productDto.toDomain()
            }
            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

