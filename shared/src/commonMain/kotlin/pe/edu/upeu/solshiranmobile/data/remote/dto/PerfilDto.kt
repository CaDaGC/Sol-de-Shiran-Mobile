package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PerfilDto(
    val id: Long,
    val nombreUsuario: String,
    val email: String,
    val persona: PersonaDto? = null,
    val fotoPerfil: String? = null
)

@Serializable
data class PersonaDto(
    val id: Long? = null,
    val nombres: String,
    val apellidos: String,
    val tipoDocumento: String,
    val numeroDocumento: String,
    val telefono: String,
    val direccion: String
)

@Serializable
data class GuardarPerfilDto(
    val nombreUsuario: String,
    val email: String,
    val persona: PersonaDto? = null
)
