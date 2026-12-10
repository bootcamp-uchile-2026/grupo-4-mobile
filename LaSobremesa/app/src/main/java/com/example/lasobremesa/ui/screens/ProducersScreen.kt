// LaSobremesa
// pantalla de productores-proveedores
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Producer
import com.example.lasobremesa.ui.components.ProducerCard
import com.example.lasobremesa.ui.viewmodel.ProducersUiState


@Composable
fun ProducersScreen(
    uiState: ProducersUiState,
    onProducerClick: (Producer) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Opcional: barra superior con título "Historia de productores" y botón volver
        Text(
            text = "Historia de productores",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.producers.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No hay productores disponibles.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.producers,
                        key = { it.id }
                    ) { producer ->
                        // Aquí usas tu tarjeta de productor (mostrando nombre, historia/descripción, etc.)
                        ProducerCard(
                            producer = producer,
                            onClick = { onProducerClick(producer) },
                            modifier = Modifier.fillMaxWidth(),
                            showStory = true
                        )
                    }
                }
            }
        }
    }
}
