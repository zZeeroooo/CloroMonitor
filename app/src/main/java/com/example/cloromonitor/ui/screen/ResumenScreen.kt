package com.example.cloromonitor.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloromonitor.R
import com.example.cloromonitor.data.model.EstadoCloro
import com.example.cloromonitor.ui.viewmodel.MainViewModel

@Composable
@Preview(name = "Pequeña", widthDp = 400, heightDp = 800)
@Preview(name = "Grande", widthDp = 700, heightDp = 800)
fun ResumenScreen(viewModel: MainViewModel = viewModel()) {
    val puntos by viewModel.puntos.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()

    val normales = puntos.count { it.estado == EstadoCloro.NORMAL }
    val advertencia = puntos.count { it.estado == EstadoCloro.ADVERTENCIA }
    val criticos = puntos.count { it.estado == EstadoCloro.CRITICO }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Encabezado()
                Spacer(modifier = Modifier.height(8.dp))
                SincronizacionChip(
                    isSyncing = isSyncing,
                    syncMessage = syncMessage,
                    onSincronizar = { viewModel.sincronizarConServidor() }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Tarjetas(normales, advertencia, criticos)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Encabezado()
                    Spacer(modifier = Modifier.height(8.dp))
                    SincronizacionChip(
                        isSyncing = isSyncing,
                        syncMessage = syncMessage,
                        onSincronizar = { viewModel.sincronizarConServidor() }
                    )
                }
                Spacer(modifier = Modifier.width(32.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Tarjetas(normales, advertencia, criticos)
                }
            }
        }
    }
}

@Composable
private fun SincronizacionChip(
    isSyncing: Boolean,
    syncMessage: String?,
    onSincronizar: () -> Unit
) {
    AssistChip(
        onClick = onSincronizar,
        enabled = !isSyncing,
        label = {
            Text(
                text = when {
                    isSyncing -> "Sincronizando API..."
                    syncMessage != null -> syncMessage
                    else -> "Sincronizar API REST"
                },
                style = MaterialTheme.typography.labelMedium
            )
        },
        leadingIcon = {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sincronizar API",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    )
}

@Composable
private fun Encabezado() {
    Image(
        painter = painterResource(id = R.drawable.logo_cloro),
        contentDescription = stringResource(R.string.resumen_logo),
        modifier = Modifier.size(110.dp)
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.resumen_titulo),
        style = MaterialTheme.typography.headlineMedium
    )
}

@Composable
private fun Tarjetas(normales: Int, advertencia: Int, criticos: Int) {
    ResumenCard(stringResource(R.string.resumen_normales), normales)
    ResumenCard(stringResource(R.string.resumen_advertencia), advertencia)
    ResumenCard(stringResource(R.string.resumen_criticos), criticos)
}

@Composable
private fun ResumenCard(titulo: String, cantidad: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.titleMedium)
            Text(
                text = pluralStringResource(
                    R.plurals.resumen_cantidad_puntos,
                    cantidad,
                    cantidad
                )
            )
        }
    }
}
