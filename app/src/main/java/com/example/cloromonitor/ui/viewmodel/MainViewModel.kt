package com.example.cloromonitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cloromonitor.data.local.AppDatabase
import com.example.cloromonitor.data.model.EstadoCloro
import com.example.cloromonitor.data.model.PuntoMedicion
import com.example.cloromonitor.data.repository.PuntoRepository
import com.example.cloromonitor.util.NotificacionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel @JvmOverloads constructor(
    application: Application,
    private val repositorio: PuntoRepository = PuntoRepository(AppDatabase.getInstance(application).puntoDao())
) : AndroidViewModel(application) {

    // Todas las mediciones guardadas (historial)
    val historial: StateFlow<List<PuntoMedicion>> = repositorio.puntos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Última medición de cada punto
    val puntos: StateFlow<List<PuntoMedicion>> = historial
        .map { lista ->
            lista.distinctBy { it.granja to it.punto }
                .sortedWith(compareBy({ it.granja }, { it.punto }))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.cargarDatosInicialesSiHaceFalta()
        }
    }

    fun sincronizarConServidor() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Sincronizando..."
            val result = repositorio.sincronizarConRemoto()
            if (result.isSuccess) {
                _syncMessage.value = "Sincronización exitosa con API REST"
            } else {
                _syncMessage.value = "Modo offline (Sin conexión con API REST)"
            }
            _isSyncing.value = false
        }
    }

    fun registrarControl(
        punto: String,
        nivel: String,
        accionCorrectiva: Boolean,
        observacion: String,
        latitud: Double? = null,
        longitud: Double? = null
    ) {
        val base = puntos.value.firstOrNull { "${it.granja} - ${it.punto}" == punto } ?: return
        val granja = base.granja
        val nombrePunto = base.punto
        val nivelCloro = nivel.replace(',', '.').toDoubleOrNull() ?: return
        val fecha = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val nuevo = PuntoMedicion(
                granja = granja,
                punto = nombrePunto,
                nivelCloro = nivelCloro,
                actualizado = fecha,
                accionCorrectiva = accionCorrectiva,
                observacion = observacion.trim(),
                latitud = latitud,
                longitud = longitud
            )
            repositorio.registrar(nuevo)
            if (nuevo.estado != EstadoCloro.NORMAL) {
                NotificacionHelper.mostrarAlerta(getApplication<Application>(), nuevo)
            }
        }
    }

    // Agrega un punto nuevo: se guarda como su primera medición
    fun agregarPunto(granja: String, punto: String, nivel: String) {
        val nivelCloro = nivel.replace(',', '.').toDoubleOrNull() ?: return
        val fecha = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val nuevo = PuntoMedicion(
                granja = granja.trim(),
                punto = punto.trim(),
                nivelCloro = nivelCloro,
                actualizado = fecha
            )
            repositorio.registrar(nuevo)
            if (nuevo.estado != EstadoCloro.NORMAL) {
                NotificacionHelper.mostrarAlerta(getApplication<Application>(), nuevo)
            }
        }
    }
}
