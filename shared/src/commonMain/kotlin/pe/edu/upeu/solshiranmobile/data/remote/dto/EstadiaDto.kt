package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class EstadiaDto(
    val idReserva: Long,
    val codigoReserva: String,
    val idCabana: Long,
    val nombreCabana: String,
    val nombreHuesped: String,
)

@Serializable
data class EstadiaActivaDto(
    val activa: Boolean,
    val requiereSeleccion: Boolean,
    val estadias: List<EstadiaDto>,
)
