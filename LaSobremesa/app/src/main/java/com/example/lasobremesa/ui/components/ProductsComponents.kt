// LaSobremesa
// componentes del menu :detalle producto
//
package com.example.lasobremesa.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Product
import coil.compose.AsyncImage

// muestra imagen y detalle de producto
@Composable
fun ProductCard(Producto: Product, producerName:String, onClick:(String) -> Unit) {
     Card(modifier = Modifier.fillMaxWidth()
         .clickable{ onClick(Producto.id.toString())
},
         colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
         ) {
         Column{
                 // Imagen desde drawable
                 AsyncImage(
                     model = Producto.fullImageUrl,
                     contentDescription = Producto.name,
                     modifier = Modifier
                         .height(120.dp)
                         .fillMaxWidth()
                         .clip(RoundedCornerShape(8.dp)),
                     contentScale = ContentScale.Crop
                 )
             Column(modifier = Modifier.padding(8.dp)){
                 Text(text = Producto.name, style = MaterialTheme.typography.bodyMedium)
                 Spacer(modifier = Modifier.height(4.dp))
                 Text(
                     text = producerName,
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant
                 )
                 Spacer(modifier = Modifier.height(4.dp))
                 val filledStars = Producto.valoration.toInt().coerceIn(0,5)
                 Row {
                     repeat(5) { index ->
                         Icon(
                             imageVector = if (index < filledStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                             contentDescription = null,
                             tint = MaterialTheme.colorScheme.primary,
                             modifier = Modifier.size(16.dp)
                         )
                     }
                     Spacer(modifier = Modifier.width(6.dp))
                     Text(
                         text = Producto.valoration.toString().replace(".", ","),
                         style = MaterialTheme.typography.bodySmall
                     )
                 }
                 Spacer(modifier = Modifier.height(4.dp))
                 Text(text = "$${Producto.price}", style = MaterialTheme.typography.titleMedium)
             }
         }
     }
}
