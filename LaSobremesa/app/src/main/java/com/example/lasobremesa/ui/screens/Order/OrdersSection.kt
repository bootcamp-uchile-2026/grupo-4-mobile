// LaSobremesa
// muestra 2 pedidos recientes o todos
//
package com.example.lasobremesa.ui.screens.Order

import android.R.attr.contentDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lasobremesa.ui.viewmodel.AccountUiState
import com.example.lasobremesa.ui.viewmodel.AccountViewModel
import com.lasobremesa.ui.theme.LaSobremesaThemeColors
import com.tuproyecto.ui.shape.AppButtonShapes

@Composable
fun OrdersSection(
    navController: NavHostController,
    state: AccountUiState,
    viewModel: AccountViewModel,
    limitToTwo: Boolean = true,
    onViewAllClick:() -> Unit = {}
) {
    //si limittotwo es true
    val listaPedidos = if (limitToTwo) {
        state.pedidos.take(2)
    } else {
        state.pedidos
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = if (limitToTwo) "Pedidos recientes" else "Mis Pedidos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (limitToTwo) "Tus últimas compras" else "Historial completo de tus compras",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (listaPedidos.isEmpty()) {
            Text(
                text = "No tienes pedidos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            listaPedidos.forEach { pedido ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Cabecera: ID y Estado
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pedido #${pedido.id}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• ${pedido.estado}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Fecha y cantidad de productos
                        val totalProd = pedido.items.sumOf { it.cantidad }
                        Text(
                            text = "${pedido.date} • $totalProd productos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Fila con miniaturas y precio total
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Miniaturas de los productos del pedido
                                pedido.items.take(3).forEach { item ->
                                    Column(
                                        modifier = Modifier.width(70.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.LightGray)
                                        ) {
                                        //Image(
                                            //painter = painterResource(id = item.image),
                                            //contentDescription = item.productName,
                                         //   modifier = Modifier.fillMaxSize(),
                                            //  contentScale = ContentScale.Crop
                                        //)
                                    }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            // Total
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$${pedido.totalPrice}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Enlace de Ver detalle
                     TextButton(
                           onClick = { navController.navigate("OrderDetailScreen/${pedido.id}") }
                     ) {
                          Text(text = "Ver detalle", fontSize = 13.sp)
                          Icon(
                               imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                               contentDescription = null,
                               modifier = Modifier.size(16.dp)
                          )
                        }
                     }
                  }
                  Spacer(modifier = Modifier.height(12.dp))
                }

                // Botón inferior para ver todos los pedidos
                if (limitToTwo) {
                    Button(
                        onClick = { viewModel.updateSelectedIndex(1) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppButtonShapes.pillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LaSobremesaThemeColors.Action.PrimaryState.Hover,
                            contentColor = LaSobremesaThemeColors.Icon.Brand
                        )
                    ) {
                        Text(
                            text = "Ver todos mis pedidos".uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = LaSobremesaThemeColors.Text.OnBrand
                        )
                    }
                }
            }
        }
    }


