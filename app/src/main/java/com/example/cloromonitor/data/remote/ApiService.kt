package com.example.cloromonitor.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("api/mediciones")
    suspend fun obtenerMediciones(): List<MedicionDto>

    @POST("api/mediciones")
    suspend fun crearMedicion(@Body medicion: MedicionDto): MedicionDto
}