package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.Resena
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.ReviewRequestDto
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.Mapper.toDomainList
import com.example.lasobremesa.data.network.Mapper.toRequestDto

class ReviewRepository(
    private val apiService: LaSobremesaApiService
) {

    /**
     * Obtiene todas las reseñas desde la API y las mapea al modelo Resena.
     */
    suspend fun getAllReviews(): List<Resena> {
        return apiService.obtenerResenas().toDomainList()
    }

    /**
     * Obtiene una reseña puntual por su ID desde la API.
     */
    suspend fun getReviewById(id: String): Resena {
        return apiService.obtenerResenaPorId(id).toDomain()
    }

    /**
     * Crea una nueva reseña en la API enviando el DTO en español.
     */
    /*suspend fun createReview(review: Resena): Resena {
        val requestDto: ReviewRequestDto = review.toRequestDto()
        return apiService.crearResena(requestDto).toDomain()
    }

    /**
     * Modifica una reseña existente por ID en la API (PATCH).
     */
    suspend fun updateReview(id: String, review: Resena): Resena {
        val requestDto: ReviewRequestDto = review.toRequestDto()
        return apiService.modificarResena(id, requestDto).toDomain()
    }

    /**
     * Elimina una reseña por ID en la API (DELETE).
     */
    suspend fun deleteReview(id: String) {
        apiService.eliminarResena(id)
    }*/
}