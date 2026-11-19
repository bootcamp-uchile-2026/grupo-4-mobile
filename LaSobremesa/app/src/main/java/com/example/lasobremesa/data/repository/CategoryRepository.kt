package com.example.lasobremesa.data.repository

import android.util.Log.e
import com.example.lasobremesa.data.model.Category
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.RetrofitClient

class CategoryRepository {
    private val apiService = RetrofitClient.apiService
    /**
     * Obtiene todas las categorías desde la API y las mapea al dominio.
     */
    suspend fun getCategories(): List<Category> {
        return try {
            val apiResponseList = apiService.obtenerCategorias()
            apiResponseList.map { it.toDomain() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
    /**
     * Obtiene una categoría específica por su ID.
     */
/*    suspend fun getCategoryById(id: Int): Category? {
        return try {
            val apiResponse = apiService.obtenerCategoriaPorId(id)
            apiResponse?.toDomain()
        } catch (e: Exception) {
            e.printStackTrace()
            println("ERROR_API_CATEGORY_BY_ID: ${e.message}")
            null
        }
    }

    /**
     * Crea una nueva categoría enviando el DTO de request.
     */
    suspend fun createCategory(category: Category): Boolean {
        return try {
            val requestDto = category.toRequestDto()
            val response = apiService.crearCategoria(requestDto)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            println("ERROR_API_CREATE_CATEGORY: ${e.message}")
            false
        }
    }
}*/
