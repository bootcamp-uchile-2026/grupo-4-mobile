//LaSobremesa
// pantalla de datos usuario
//
package com.example.lasobremesa.ui.screens.Account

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.network.RetrofitClient
import com.example.lasobremesa.data.repository.UserRepository
import com.example.lasobremesa.data.session.SessionProvider
import com.example.lasobremesa.ui.viewmodel.DataUserviewmodel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.lasobremesa.ui.components.BirthDateOutlinedTextField
import com.example.lasobremesa.ui.components.extraerDigitosTelefono
import com.example.lasobremesa.ui.components.extraerPrefijoTelefono
import com.example.lasobremesa.ui.components.formatearRutApi
import com.example.lasobremesa.ui.components.prefijosTelefono
import com.example.lasobremesa.ui.components.validarPassword
import com.example.lasobremesa.ui.components.validarRut
import com.example.lasobremesa.ui.components.validateBirthDateDigits

@Composable
fun DataUserScreen(
    dataUserViewmodel: DataUserviewmodel = remember {
        DataUserviewmodel(UserRepository(RetrofitClient.apiService))
    },
    userId: Int? = null,
    isCreateMode: Boolean = false,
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
    var telefonoError by remember { mutableStateOf<String?>(null)}
    var prefijoTelefono by remember { mutableStateOf(extraerPrefijoTelefono(telefono))}
    var rut by remember { mutableStateOf("")}
    var rutError by remember { mutableStateOf<String?>(null)}
    var fechaNacimiento by remember { mutableStateOf("")}
    var fechaNacimientoError by remember { mutableStateOf<String?>(null)}
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("")}
    var passwordError by remember { mutableStateOf<String?>(null)}
    var passwordVisible by remember { mutableStateOf(false)}
    var confirmPasswordVisible by remember { mutableStateOf(false)}
    var imagen by remember { mutableStateOf("")}
    var proveedorId by remember { mutableStateOf(0) }

    fun cargarCamposDesdeUsuario() {
        nombre = user?.name.orEmpty()
        apellido = user?.surname.orEmpty()
        email = user?.email.orEmpty()
        telefono = user?.phone.orEmpty()
        prefijoTelefono = extraerPrefijoTelefono(telefono)
        rut = user?.rut.orEmpty()
        fechaNacimiento = user?.birthdate.orEmpty()
        password = ""
        confirmPassword = ""
        telefonoError = null
        rutError = null
        fechaNacimientoError = null
        passwordError = null
        imagen = ""
        proveedorId = 0
    }

    // Solo carga usuario por ID cuando estamos en modo edición
    LaunchedEffect(effectiveUserId, isCreateMode) {
        if (!isCreateMode && effectiveUserId != null && user == null) {
            dataUserViewmodel.cargarUsuarioPorId(effectiveUserId)
        }
    }

    // Rellena los campos automáticamente cuando llega o cambia el usuario (solo en edición)
    LaunchedEffect(user, isCreateMode) {
        if (!isCreateMode && user != null) {
            cargarCamposDesdeUsuario()
        }
    }

    LaunchedEffect(isSaving, statusMessage, isCreateMode) {
        val expectedSuccessMessage = if (isCreateMode) {
            "Perfil creado correctamente"
        } else {
            "Datos actualizados correctamente"
        }
        if (!isSaving && statusMessage == expectedSuccessMessage) {
            onNavigateBack()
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
                text = if (isCreateMode) "Crear cuenta" else "Editar datos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (isEditing || isCreateMode) {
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

            // Habilitado al crear cuenta; bloqueado como antes al editar datos
            OutlinedTextField(
                value = email,
                onValueChange = { if (isCreateMode) email = it },
                label = { Text("Email") },
                singleLine = true,
                enabled = isCreateMode && !isSaving,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                prefijosTelefono.forEach { prefijo ->
                    FilterChip(
                        selected = prefijoTelefono == prefijo,
                        onClick = {
                            prefijoTelefono = prefijo
                            val digitos = extraerDigitosTelefono(telefono)
                            telefono = if (digitos.isEmpty()) "" else "$prefijo$digitos"
                            telefonoError = null
                        },
                        label = { Text(prefijo) },
                        enabled = !isSaving
                    )
                }
            }

            OutlinedTextField(
                value = telefono,
                onValueChange = { nuevoValor ->
                    val prefijoDetectado = prefijosTelefono.firstOrNull { nuevoValor.startsWith(it) } ?: prefijoTelefono
                    prefijoTelefono = prefijoDetectado
                    val digitos = extraerDigitosTelefono(nuevoValor)
                    telefono = if (digitos.isEmpty() && nuevoValor.isEmpty()) "" else "$prefijoDetectado$digitos"
                    telefonoError = null
                },
                label = { Text("Teléfono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = telefonoError != null,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rut,
                onValueChange = {
                    rut = it
                    rutError = null
                },
                label = { Text("RUT") },
                placeholder = { Text("12345678-5") },
                singleLine = true,
                isError = rutError != null,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )
            if (rutError != null) {
                Text(
                    text = rutError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            BirthDateOutlinedTextField(
                fechaNacimiento = fechaNacimiento,
                fechaNacimientoError = fechaNacimientoError,
                enabled = !isSaving,
                onValueChange = { digits ->
                    fechaNacimiento = digits
                    fechaNacimientoError = null
                }
            )


            if (isCreateMode) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                    },
                    label = { Text("Contraseña") },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                }
                            )
                        }
                    },
                    singleLine = true,
                    isError = passwordError != null,
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusEvent { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    delay(150)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                        }
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        passwordError = null
                    },
                    label = { Text("Confirmar contraseña") },
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (confirmPasswordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                }
                            )
                        }
                    },
                    singleLine = true,
                    isError = passwordError != null,
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusEvent { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    delay(150)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                        }
                )
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateBack,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Volver")
                }

                    Button(
                        onClick = {
                            val prefijoActual = extraerPrefijoTelefono(telefono)
                            val digitosTelefono = extraerDigitosTelefono(telefono)
                            val errorRut = validarRut(rut)
                            val birthDateResult = validateBirthDateDigits(fechaNacimiento)
                            val errorFecha = birthDateResult.errorMessage
                            val fechaFormateada = birthDateResult.formattedDate ?: fechaNacimiento.trim()

                            telefonoError = null
                            rutError = null
                            fechaNacimientoError = null
                            passwordError = null

                            if (isCreateMode) {
                                val errorPassword = validarPassword(password)
                                when {
                                    digitosTelefono.length !=8 -> {
                                        telefonoError = "El telefono debe tener 8 digitos"
                                    }
                                    errorRut != null -> {
                                        rutError = errorRut
                                    }
                                    errorFecha != null -> {
                                        fechaNacimientoError = errorFecha
                                    }
                                    errorPassword !=null -> {
                                        passwordError = errorPassword
                                    }
                                    password.isBlank() -> {
                                        passwordError = "debes ingresar contraseña"
                                    }
                                    password != confirmPassword -> {
                                        passwordError = "las contraseñas no coinciden"
                                    }
                                    else -> {
                                        val prefijoCrear =  extraerPrefijoTelefono(telefono)
                                        val digitosCrear = extraerDigitosTelefono(telefono)
                                        dataUserViewmodel.crearMiPerfil(
                                            nombre = nombre.trim(),
                                            apellido = apellido.trim(),
                                            email = email.trim(),
                                            telefono = "$prefijoCrear$digitosCrear",
                                            rut = formatearRutApi(rut),
                                            fechaNacimiento = fechaFormateada.trim(),
                                            password = password,
                                            confirmarPassword = confirmPassword
                                            //imagen = imagen,
                                            //proveedorId = proveedorId
                                        )
                                    }
                                }
                            } else { //modo edicion
                                val prefijoEdicion = extraerPrefijoTelefono(telefono)
                                val digitosEdicion = extraerDigitosTelefono(telefono)
                                when {
                                    digitosEdicion.length != 8 -> {
                                        telefonoError = "El telefono debe tener 8 digitos"
                                    }
                                    errorRut != null -> {
                                        rutError = errorRut
                                    }
                                    errorFecha != null -> {
                                        fechaNacimientoError = errorFecha
                                    }
                                    else -> {
                                        dataUserViewmodel.actualizarMiPerfil(
                                            userId = targetId ?: 0,
                                            nombre = nombre.trim(),
                                            apellido = apellido.trim(),
                                            email = email.trim(),
                                            telefono = "$prefijoEdicion$digitosEdicion",
                                            rut = formatearRutApi(rut),
                                            fechaNacimiento = fechaFormateada.trim(),
                                            password = password
                                        )
                                    }
                                }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isSaving) "Guardando..." else "Guardar")
                    }
                }
            }
        }// fin fun datauserscreen

