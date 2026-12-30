// LaSobremesa
// pantalla de busqueda : no implementada
//
package com.example.lasobremesa.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lasobremesa.data.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String = "",
    onQueryChange: (String) -> Unit,
    results: List<Product>,
    isLoading: Boolean,
    onProductClick: (Product) -> Unit,
    onNavigateTo: (String) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localQuery by remember { mutableStateOf(query) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    // Mantiene sincronizado el texto si entras con un query inicial
    LaunchedEffect(query) {
        if (query != localQuery) {
            localQuery = query
        }
    }

    // Abre el foco y el teclado automáticamente al entrar a SearchScreen
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val sugerencias = remember(localQuery, results) {
        val q = localQuery.trim()
        if (q.isEmpty()) emptyList()
        else results
            .map { it.name }
            .distinct()
            .filter { it.contains(q, ignoreCase = true) }
            .take(6)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Búsqueda") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = localQuery,
                onValueChange = { nuevoTexto ->
                    localQuery = nuevoTexto
                    onQueryChange(nuevoTexto)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                placeholder = { Text("Buscar productos...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar"
                    )
                },
                trailingIcon = {
                    if (localQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            localQuery = ""
                            onQueryChange("")
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboardController?.hide()
                    }
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                localQuery.isBlank() -> {
                    Text(
                        text = "Escribe algo para buscar en el catálogo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                results.isEmpty() -> {
                    Text(
                        text = "No se encontraron resultados para \"$localQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Sugerencias tipo autocompletado arriba
                        items(sugerencias) { sugerencia ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        localQuery = sugerencia
                                        onQueryChange(sugerencia)
                                        keyboardController?.hide()
                                        onNavigateTo("catalog_search?query=${android.net.Uri.encode(sugerencia)}")
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sugerencia,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.NorthWest,
                                    contentDescription = "Usar sugerencia",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider()
                        }
                        item { Spacer(modifier = Modifier.height(8.dp)) }

                    }
                }
            }
        }
    }
}

