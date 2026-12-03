package com.example.cloromonitor.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cloromonitor.ui.viewmodel.UserUiState

@Composable
fun UserScreen(
    state: UserUiState,
    onSearch: (String) -> Unit,
    onReload: () -> Unit
) {
    var search by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Usuarios de la API",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                onSearch(it)
            },
            label = { Text("Buscar usuario") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onReload,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Recargar usuarios")
        }

        when {
            state.isLoading -> {
                CircularProgressIndicator()
                Text("Cargando usuarios...")
            }

            state.error != null -> {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error
                )

                Button(onClick = onReload) {
                    Text("Reintentar")
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.users) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("Usuario: ${user.username}")
                                Text("Correo: ${user.email}")
                                Text("ID: ${user.id}")
                            }
                        }
                    }
                }
            }
        }
    }
}