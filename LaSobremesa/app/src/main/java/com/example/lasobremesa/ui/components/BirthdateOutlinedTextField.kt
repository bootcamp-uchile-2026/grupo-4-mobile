// LaSobremesa
// fecha nacimiento
//
package com.example.lasobremesa.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun BirthDateOutlinedTextField(
    fechaNacimiento: String,
    fechaNacimientoError: String?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = fechaNacimiento,
        onValueChange = { raw ->
            onValueChange(raw.filter { it.isDigit() }.take(8))
        },
        label = { Text("Fecha de nacimiento") },
        placeholder = { Text("AAAA-MM-DD") },
        singleLine = true,
        isError = fechaNacimientoError != null,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        visualTransformation = DateYyyyMmDdTransformation(),
        modifier = modifier.fillMaxWidth()
    )

    if (fechaNacimientoError != null) {
        Text(
            text = fechaNacimientoError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}