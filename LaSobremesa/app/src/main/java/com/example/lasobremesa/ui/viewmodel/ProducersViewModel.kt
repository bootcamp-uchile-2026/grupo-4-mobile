//LaSobremesa
// vista de productores
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.data.repository.ProducerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProducersUiState(
    val isLoading: Boolean = false,
    val producers: List<Producer> = emptyList(),
    val errorMessage: String? = null
)

class ProducersViewModel(
    private val producerRepository: ProducerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProducersUiState(isLoading = true))
    val uiState: StateFlow<ProducersUiState> = _uiState.asStateFlow()

    init {
        loadProducers()
    }

    fun loadProducers() {
        viewModelScope.launch {
            _uiState.value = ProducersUiState(isLoading = true)
            val result = producerRepository.obtenerProveedores()
            _uiState.value = ProducersUiState(
                isLoading = false,
                producers = result
            )
        }
    }
}
