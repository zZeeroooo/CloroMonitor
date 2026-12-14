package com.example.cloromonitor.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cloromonitor.R
import com.example.cloromonitor.data.model.ControlErrores
import com.example.cloromonitor.data.model.ControlUiState
import com.example.cloromonitor.data.model.PuntoMedicion
import com.example.cloromonitor.ui.viewmodel.ControlViewModel
import com.example.cloromonitor.ui.viewmodel.MainViewModel
import com.example.cloromonitor.util.UbicacionHelper

@Composable
fun RegistroControlScreen(
    controlViewModel: ControlViewModel,
    mainViewModel: MainViewModel,
    onRegistrar: () -> Unit
) {
    val estado by controlViewModel.uiState.collectAsStateWithLifecycle()
    val errores by controlViewModel.errores.collectAsStateWithLifecycle()
    val puntos by mainViewModel.puntos.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var mensajeUbicacion by remember { mutableStateOf<Int?>(null) }

    val obtenerUbicacion = {
        UbicacionHelper.obtenerUbicacion(context) { location ->
            if (location != null) {
                controlViewModel.onUbicacionChange(location.latitude, location.longitude)
                mensajeUbicacion = null
            } else {
                mensajeUbicacion = R.string.error_ubicacion_no_obtenida
            }
        }
    }

    val lanzadorUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        if (permisos.values.any { it }) {
            obtenerUbicacion()
        } else {
            mensajeUbicacion = R.string.error_permiso_ubicacion
        }
    }

    RegistroControlScreenContent(
        estado = estado,
        errores = errores,
        puntos = puntos,
        mensajeUbicacion = mensajeUbicacion,
        onPuntoChange = controlViewModel::onPuntoChange,
        onNivelCloroChange = controlViewModel::onNivelCloroChange,
        onAccionCorrectivaChange = controlViewModel::onAccionCorrectivaChange,
        onObservacionChange = controlViewModel::onObservacionChange,
        onSolicitarUbicacion = {
            val permitido = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
            if (permitido) {
                obtenerUbicacion()
            } else {
                lanzadorUbicacion.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        onSubmit = {
            if (controlViewModel.validarFormulario()) {
                mainViewModel.registrarControl(
                    estado.punto,
                    estado.nivelCloro,
                    estado.accionCorrectiva,
                    estado.observacion,
                    estado.latitud,
                    estado.longitud
                )
                onRegistrar()
            }
        }
    )
}

@Composable
fun RegistroControlScreenContent(
    estado: ControlUiState,
    errores: ControlErrores,
    puntos: List<PuntoMedicion>,
    mensajeUbicacion: Int?,
    onPuntoChange: (String) -> Unit,
    onNivelCloroChange: (String) -> Unit,
    onAccionCorrectivaChange: (Boolean) -> Unit,
    onObservacionChange: (String) -> Unit,
    onSolicitarUbicacion: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.registro_titulo),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.registro_punto),
            style = MaterialTheme.typography.titleMedium
        )
        puntos.forEach { punto ->
            val nombre = "${punto.granja} - ${punto.punto}"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPuntoChange(nombre) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = estado.punto == nombre,
                    onClick = { onPuntoChange(nombre) }
                )
                Text(text = nombre)
            }
        }
        errores.punto?.let { idError ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = stringResource(R.string.error_icono),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(idError),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = estado.nivelCloro,
            onValueChange = onNivelCloroChange,
            label = { Text(stringResource(R.string.registro_nivel)) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null) },
            trailingIcon = {
                if (errores.nivelCloro != null) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = stringResource(R.string.error_icono),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = errores.nivelCloro != null,
            supportingText = { errores.nivelCloro?.let { Text(stringResource(it)) } },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAccionCorrectivaChange(!estado.accionCorrectiva) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = estado.accionCorrectiva,
                onCheckedChange = onAccionCorrectivaChange
            )
            Text(text = stringResource(R.string.registro_accion))
        }

        AnimatedVisibility(visible = estado.accionCorrectiva) {
            OutlinedTextField(
                value = estado.observacion,
                onValueChange = onObservacionChange,
                label = { Text(stringResource(R.string.registro_observacion)) },
                minLines = 3,
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                trailingIcon = {
                    if (errores.observacion != null) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = stringResource(R.string.error_icono),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                isError = errores.observacion != null,
                supportingText = { errores.observacion?.let { Text(stringResource(it)) } },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onSolicitarUbicacion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                stringResource(
                    if (estado.latitud == null) R.string.registro_obtener_ubicacion
                    else R.string.registro_ubicacion_obtenida
                )
            )
        }

        estado.latitud?.let { lat ->
            Text(stringResource(R.string.registro_coordenadas, lat, estado.longitud ?: 0.0))
        }
        mensajeUbicacion?.let { idMensaje ->
            Text(stringResource(idMensaje), color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.registro_registrar))
        }
    }
}
