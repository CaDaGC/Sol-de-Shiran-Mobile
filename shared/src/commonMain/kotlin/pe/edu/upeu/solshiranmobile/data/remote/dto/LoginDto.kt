package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class LoginResponseDto(
    val token: String,
    val userId: Long,
    val nombre: String,
    val email: String,
    val rol: String,
)

@Serializable
data class SesionGuardadaDto(
    val token: String,
    val idUsuario: Long,
    val nombreUsuario: String,
    val correo: String,
    val rol: String,
    val expiraEn: Long,
)
