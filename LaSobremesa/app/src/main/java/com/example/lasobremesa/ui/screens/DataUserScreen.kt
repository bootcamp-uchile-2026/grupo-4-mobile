package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.ui.viewmodel.DataUserViewmodel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DataUserScreen(
    dataUserViewmodel: DataUserViewmodel = remember {
        DataUserViewmodel(UserRepository(RetrofitClient.apiService))
    },
    userId: Int? = null,
    onNavigateBack: () -> Unit = {}
) {
    val sessionUserId by SessionProvider.userSessionManager.userId.collectAsState()
    val effectiveUserId = userId ?: sessionUserId
    val coroutineScope = rememberCoroutineScope()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    val user by dataUserViewmodel.userState.collectAsState()
    val isSaving by dataUserViewmodel.isSaving.collectAsState()
    val statusMessage by dataUserViewmodel.statusMessage.collectAsState()

    var isEditing by remember { mutableStateOf(true) }

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    fun cargarCamposDesdeUsuario() {
        nombre = user?.name.orEmpty()
        apellido = user?.surname.orEmpty() // Ajusta al nombre exacto de la propiedad de apellido en tu modelo User
        email = user?.email.orEmpty()
        telefono = user?.phone.orEmpty()
        password = ""
    }

    LaunchedEffect(effectiveUserId) {
        if (effectiveUserId != null && user == null) {
            dataUserViewmodel.cargarUsuarioPorId(effectiveUserId)
        }
    }

    // Rellena los campos automáticamente cuando llega o cambia el usuario
    LaunchedEffect(user) {
        if (user != null) {
            cargarCamposDesdeUsuario()
        }
    }

    val currentUser = user
    val targetId = currentUser?.id ?: effectiveUserId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Editar datos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (isEditing) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = apellido,
                onValueChange = { apellido = it },
                label = { Text("Apellido") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            /*OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Nueva contraseña (opcional)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
                    .bringIntoViewRequester(bringIntoViewRequester)
                    .onFocusEvent {focusState -> if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(150)
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                }
            )*/

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick  = onNavigateBack,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Volver")
                }

                Button(
                    onClick = {
                        if (targetId != null) {
                            dataUserViewmodel.actualizarUsuario(
                                userId = targetId,
                                nombre = nombre,
                                apellido = apellido,
                                email = email,
                                telefono = telefono,
                                password = password
                            )
                            onNavigateBack()
                        }
                    },
                    enabled = !isSaving
                ) {
                    Text(if (isSaving) "Guardando..." else "Guardar")
                }
            }
        } else {
            Button(
                onClick = {
                    cargarCamposDesdeUsuario()
                    isEditing = true
                },
                enabled = !isSaving && targetId != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Editar datos")
            }
        }
    }
}
