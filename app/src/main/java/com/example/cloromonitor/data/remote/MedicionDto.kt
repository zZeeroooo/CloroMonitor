package com.example.cloromonitor.data.remote

data class MedicionDto(
    val id: Long? = null,
    val granja: String,
    val punto: String,
    val nivelCloro: Double,
    val actualizado: String,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val accionCorrectiva: Boolean = false,
    val observacion: String? = ""
)