//LaSobremesa
// pantalla de pasos para suscribirse el ucuario y paso uno
//
package com.example.lasobremesa.ui.screens.Subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Address
import com.example.lasobremesa.data.model.casaItems
import com.example.lasobremesa.data.model.picnicItems
import com.example.lasobremesa.ui.viewmodel.Subscriptions.MySubscriptionUiState


@Composable
fun SubscriptionStepBanner(
    title: String,
    stepLabel: String? = null,
    currentStep: Int, // 1 = Entrega, 2 = Pago, 3 = Confirmación
    onBack: () -> Unit,
    onSelectStep: (Int) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) { val steps = listOf(
        1 to "1. Entrega",
        2 to "2. Pago")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) { TextButton(onClick = onBack) {
                Text("< Volver", color = Color(0xFF3B2415)) }
            Spacer(modifier = Modifier.weight(1f))
            if (stepLabel != null) {
                Text(text = stepLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B5B4E),
                    modifier = Modifier.padding(end = 16.dp))
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3B2415),
            modifier = Modifier.padding(horizontal = 16.dp))

        if (currentStep in 1..2) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) { steps.forEach { (stepNumber, label) ->
                    val isSelected = stepNumber == currentStep
                    val canJump = stepNumber < currentStep
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) Color(0xFFE5DEFF) else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF7B61FF) else Color(0xFF9C9188)),
                        modifier = Modifier.clickable(enabled = canJump) { onSelectStep(stepNumber) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = Color(0xFF3B2415),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) } }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDEA)),
                border = BorderStroke(1.dp, Color(0xFFB3261E)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) { Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFB3261E),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
            } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionDeliveryScreen(
    uiState: MySubscriptionUiState,
    addresses: List<Address>,
    onBack: () -> Unit,
    onSaveDelivery: (deliveryDays: List<Int>, kitStyle: String, gifts: List<String>, addressId: Int?,
            addressLabel:String?) -> Unit,
    onNextToPayment: () -> Unit
) { val deliveryOptions = listOf(
        "Primer viernes de cada mes" to 5,
        "Último viernes de cada mes" to 25)
    val selectedGifts = remember(uiState.gifts){
        mutableStateListOf<String>().apply {
            addAll(uiState.gifts.flatMap{it.split(",")}.map {it.trim()}.filter{it.isNotEmpty()})
        }
    }
    var selectedDays by remember(uiState.deliveryDays) {
        mutableStateOf(uiState.deliveryDays.ifEmpty { listOf(5) }) }
    var kitStyle by remember(uiState.kitStyle) {
        mutableStateOf(uiState.kitStyle.ifBlank { "picnic" }) }
    var giftsText by remember(uiState.gifts) {
        mutableStateOf(selectedGifts.joinToString(", ")) }
    var selectedAddressId by remember(uiState.addressId, addresses) {
        mutableStateOf(uiState.addressId ?: addresses.firstOrNull()?.id) }

    val plan = uiState.selectedPlan
    val maxDeliveries = uiState.maxDeliveries.coerceAtLeast(1)
    val deliveryAllowanceText = if (maxDeliveries == 1) {
        "Tu plan permite 1 entrega mensual."
    } else { "Tu plan permite entre 1 y $maxDeliveries entregas mensuales." }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) { SubscriptionStepBanner(
            title = "Organiza tus entregas",
            stepLabel = "PASO 1 DE 2",
            currentStep = 1,
            onBack = onBack,
            onSelectStep = {},
            errorMessage = uiState.errorMessage)
        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            plan?.let { selectedPlan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFF6F2EA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Plan seleccionado",
                            style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = selectedPlan.planName,
                            fontWeight = FontWeight.Bold)
                        Text("Precio mensual: $${selectedPlan.price}") }
                }
                Spacer(modifier = Modifier.height(14.dp)) }

            Text(
                text = "Días de entrega",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = deliveryAllowanceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))

            selectedDays.forEachIndexed { index, currentDay ->
                var expanded by remember(index) { mutableStateOf(false) }
                val currentLabel = deliveryOptions.firstOrNull { it.second == currentDay }?.first
                    ?: deliveryOptions.first().first

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFD0C4B8)),
                    color = Color.Transparent
                ) { Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Entrega ${index + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) { OutlinedTextField(
                                value = currentLabel,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }) {
                                deliveryOptions.forEach { (label, dayValue) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedDays = selectedDays.toMutableList().apply {
                                                this[index] = dayValue }
                                            expanded = false }) } }
                        } } }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = {
                    if (selectedDays.size < maxDeliveries) {
                        val nextDay = if (selectedDays.lastOrNull() == 5) 25 else 5
                        selectedDays = selectedDays + nextDay }
                },
                enabled = selectedDays.size < maxDeliveries,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Agregar otra entrega")
            }
            Spacer(modifier = Modifier.height(14.dp))

            val kitOptions = listOf("picnic" to "Picnic", "casa" to "Casa")
            val selectedGifts = remember { mutableStateListOf<String>() }
            val currentItems = if (kitStyle.equals("picnic", ignoreCase = true)
                ) picnicItems else casaItems

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Estilo de kit",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()
                ) {
                    kitOptions.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = kitStyle.equals(value, ignoreCase = true),
                            onClick = { kitStyle = value },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = kitOptions.size)
                        ) { Text(label) } }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            //elegir regalos segun kit
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Elige tus regalos",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(currentItems, key = { it.id }) { item ->
                    val isSelected = selectedGifts.contains(item.name)

                    Card(
                        onClick = {
                            if (isSelected) selectedGifts.remove(item.name)
                            else selectedGifts.add(item.name)
                            giftsText = selectedGifts.joinToString(", ")
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else
                                MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.widthIn(min = 140.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            Text(
                text = "Dirección de despacho",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            if (addresses.isEmpty()){
                Text(text = "Ingresa direcciones o inicia sesion.",
                    style = MaterialTheme.typography.bodyMedium)
            } else {
                addresses.forEach { address ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                            .clickable { selectedAddressId = address.id }
                    ) { RadioButton(
                            selected = selectedAddressId == address.id,
                            onClick = { selectedAddressId = address.id })
                        val formattedAddress =
                            "${address.street} ${address.number}, ${address.commune}, ${address.city}"
                        Text(text = formattedAddress) } }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { val gifts = selectedGifts.flatMap{it.split(",")}.map { it.trim() }
                        .filter { it.isNotEmpty() }.distinct()
                    val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId}
                    val addressLabel = selectedAddress?.let {addr ->
                        "${addr.street} ${addr.number}, ${addr.commune}, ${addr.city}"
                    }
                    onSaveDelivery(selectedDays, kitStyle.trim(), gifts, selectedAddressId, addressLabel)
                    onNextToPayment()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6E5A)),
                modifier = Modifier.fillMaxWidth()
                    .height(52.dp)
            ) { Text("Continuar al pago", fontWeight = FontWeight.SemiBold)
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Volver", color = Color(0xFF3B2415)) }
        }
    }
}


