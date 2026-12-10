// LaSobremesa
// muestra las reseñas de un producto
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Resena
import com.example.lasobremesa.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val reviews: List<Resena> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ReviewViewModel(
    private val reviewRepository: ReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    fun loadReviewsForProduct(productId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val allReviews = reviewRepository.getAllReviews()
                val productReviews = allReviews.filter { it.productId == productId }
                _uiState.value = ReviewUiState(
                    reviews = productReviews,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = ReviewUiState(
                    reviews = emptyList(),
                    isLoading = false,
                    errorMessage = e.message ?: "No se pudieron cargar las reseñas"
                )
            }
        }
    }
}
