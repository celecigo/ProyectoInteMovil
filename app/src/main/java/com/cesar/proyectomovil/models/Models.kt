package com.cesar.proyectomovil.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val correo: String,
    val contraseña: String
)

data class LoginResponse(
    val token: String?,
    val user: User?,
    val nombre: String?,
    val error: String?
)

data class User(
    val id: Int,
    val nombre: String,
    val apellido: String?,
    val tipo: String 
)

data class RegistroRequest(
    val documento: String,
    val nombre: String,
    val apellido: String,
    val correo: String,
    @SerializedName("contraseña") val contrasena: String,
    val direccion: String,
    val fecha_nacimiento: String,
    val nit_eps: String,
    val tipo: String = "paciente"
)

data class ApiResponse(
    val success: Boolean?,
    val message: String?,
    val error: String?
)

data class Especialidad(
    val id: Int,
    val nombre: String
)

data class AgendarCitaRequest(
    val tipoCita: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val nombreCompleto: String,
    val documentoIdentidad: String,
    val telefono: String,
    val correo: String,
    val motivo: String
)

data class Cita(
    val id: Int,
    val tipoCita: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val nombreCompleto: String,
    val motivo: String,
    val estado: String?
)
