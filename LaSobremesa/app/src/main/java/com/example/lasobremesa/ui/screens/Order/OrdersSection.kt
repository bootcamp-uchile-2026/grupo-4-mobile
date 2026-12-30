// LaSobremesa
// muestra todos los pedidos
//
package com.example.lasobremesa.ui.screens.Order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lasobremesa.ui.components.formatOrderDate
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
    onViewAllClick: () -> Unit = { viewModel.updateSelectedIndex(1) },
    modifier: Modifier = Modifier
) {
    val listaPedidos = if (limitToTwo) state.pedidos.take(2) else state.pedidos

    Column(
        modifier = modifier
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
                        containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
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
                                text = "• ${pedido.status}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val totalProd = if (pedido.items.isNotEmpty()) {
                            pedido.items.sumOf { it.quantity }
                        } else {
                            pedido.totalItems
                        }

                        Text(
                            text = "${formatOrderDate(pedido.date)} - $totalProd productos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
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

                            TextButton(
                                onClick = {
                                    if (pedido.id > 0) {
                                        navController.navigate("OrderDetailScreen/${pedido.id}") {
                                            launchSingleTop = true
                                        }
                                    }
                                }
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
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (limitToTwo) {
            Button(
                onClick = onViewAllClick,
                modifier = Modifier.fillMaxWidth(),
                shape = AppButtonShapes.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LaSobremesaThemeColors.Action.PrimaryState.Hover,
                    contentColor = LaSobremesaThemeColors.Icon.Brand
                )
            ) {
                Text(
                    text = "VER TODOS MIS PEDIDOS",
                    style = MaterialTheme.typography.labelSmall,
                    color = LaSobremesaThemeColors.Text.OnBrand
                )
            }
        }
    }
}
