// LaSobremesa
// componentes genericos reutilizables
//
package com.example.lasobremesa.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lasobremesa.ui.theme.LaSobremesaThemeColors
import com.tuproyecto.ui.shape.AppButtonShapes
import com.tuproyecto.ui.shape.LaSobremesaShapes
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        content()
    }
}

@Composable
fun BenefitRowItem(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String? = null,
    info: String? = null,
    description: String? = null,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = LaSobremesaShapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Column(modifier = Modifier.padding(16.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Normal)

            //subtitulo si viene definido
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
            }
            //info si vene definida
            if (!info.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = info, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = AppButtonShapes.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LaSobremesaThemeColors.Action.PrimaryState.Hover,
                    contentColor = LaSobremesaThemeColors.Icon.Brand
                )
            ) {
                Text(
                    text = buttonText.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = LaSobremesaThemeColors.Text.OnBrand
                )
            }
        }
    }
}

fun formatOrderDate(rawDate: String): String {
    return try {
        val odt = OffsetDateTime.parse(rawDate)
        val local = odt.atZoneSameInstant(ZoneId.systemDefault())
        local.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    } catch (_: Exception){
        rawDate.take(16).replace('T',' ')
    }
}