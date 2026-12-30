// LaSobremesa
// muestra productores
//
package com.example.lasobremesa.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.lasobremesa.data.model.Producer

@Composable
fun ProducerCard(
    producer: Producer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showStory: Boolean = false
) {
    // Buscamos la imagen principal; si no hay ninguna marcada como isMain, usamos la primera
    val mainImage = producer.images.firstOrNull { it.isMain } ?: producer.images.firstOrNull()

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!showStory) {
                // ==========================================
                // MODO INICIO: Solo imagen principal + nombre
                // ==========================================
                if (mainImage != null) {
                    AsyncImage(
                        model = mainImage.route,
                        contentDescription = producer.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp) // Ajusta esta altura según el tamaño de tus tarjetas en Inicio
                    )
                }

                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = producer.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                // =========================================================
                // MODO HISTORIA (Menú Más): Todas las imágenes + descripción
                // =========================================================
                if (producer.images.isNotEmpty()) {
                    if (producer.images.size == 1) {
                        // Si solo tiene 1 imagen, ocupa todo el ancho
                        AsyncImage(
                            model = producer.images.first().route,
                            contentDescription = producer.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    } else {
                        // Si tiene varias imágenes, se muestran en una galería horizontal deslizable
                        LazyRow(
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(producer.images) { img ->
                                AsyncImage(
                                    model = img.route,
                                    contentDescription = producer.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(220.dp)
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = producer.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = producer.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Origen: ${producer.origin}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Comuna: ${producer.commune}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Región: ${producer.region}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}



