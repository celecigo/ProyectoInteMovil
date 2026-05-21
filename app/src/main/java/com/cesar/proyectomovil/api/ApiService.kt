package com.cesar.proyectomovil.api

import com.cesar.proyectomovil.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("/registro")
    suspend fun registro(@Body request: RegistroRequest): Response<ApiResponse>

    @GET("/api/especialidades")
    suspend fun getEspecialidades(@Header("Authorization") token: String): Response<List<Especialidad>>

    @POST("/api/agendar-cita")
    suspend fun agendarCita(
        @Header("Authorization") token: String,
        @Body request: AgendarCitaRequest
    ): Response<ApiResponse>

    @GET("/api/mis-citas")
    suspend fun getMisCitas(@Header("Authorization") token: String): Response<List<Cita>>

    @DELETE("/api/cita/{id}")
    suspend fun eliminarCita(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse>
}
