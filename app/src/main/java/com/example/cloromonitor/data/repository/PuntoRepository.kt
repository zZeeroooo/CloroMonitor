package com.example.cloromonitor.data.repository

import com.example.cloromonitor.data.local.PuntoDao
import com.example.cloromonitor.data.model.PuntoMedicion
import com.example.cloromonitor.data.remote.ApiService
import com.example.cloromonitor.data.remote.MedicionDto
import com.example.cloromonitor.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

class PuntoRepository(
    private val dao: PuntoDao,
    private val api: ApiService = RetrofitClient.api
) {

    val puntos: Flow<List<PuntoMedicion>> = dao.observarPuntos()

    suspend fun sincronizarConRemoto(): Result<List<PuntoMedicion>> {
        return try {
            val remotasDto = api.obtenerMediciones()
            val mediciones = remotasDto.map { it.toDomain() }
            if (mediciones.isNotEmpty()) {
                dao.insertarTodos(mediciones)
            }
            Result.success(mediciones)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrar(punto: PuntoMedicion) {
        dao.insertar(punto)
        try {
            api.crearMedicion(punto.toDto())
        } catch (_: Exception) {
            // Guardado localmente en Room; sincronización remota falló (offline)
        }
    }

    suspend fun cargarDatosInicialesSiHaceFalta() {
        val syncResult = sincronizarConRemoto()
        if (syncResult.isFailure && dao.contar() == 0) {
            dao.insertarTodos(
                listOf(
                    PuntoMedicion(granja = "Granja Norte", punto = "Galpón 1", nivelCloro = 0.8, actualizado = "16-10-2026 09:30"),
                    PuntoMedicion(granja = "Granja Norte", punto = "Galpón 2", nivelCloro = 0.4, actualizado = "16-10-2026 09:32"),
                    PuntoMedicion(granja = "Granja Sur", punto = "Estanque", nivelCloro = 2.4, actualizado = "16-10-2026 09:35"),
                    PuntoMedicion(granja = "Granja Sur", punto = "Galpón 3", nivelCloro = 1.1, actualizado = "16-10-2026 09:40")
                )
            )
        }
    }

    private fun MedicionDto.toDomain() = PuntoMedicion(
        id = id?.toInt() ?: 0,
        granja = granja,
        punto = punto,
        nivelCloro = nivelCloro,
        actualizado = actualizado,
        latitud = latitud,
        longitud = longitud,
        accionCorrectiva = accionCorrectiva,
        observacion = observacion ?: ""
    )

    private fun PuntoMedicion.toDto() = MedicionDto(
        id = if (id == 0) null else id.toLong(),
        granja = granja,
        punto = punto,
        nivelCloro = nivelCloro,
        actualizado = actualizado,
        latitud = latitud,
        longitud = longitud,
        accionCorrectiva = accionCorrectiva,
        observacion = observacion
    )
}
