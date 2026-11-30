package pe.edu.upeu.solshiranmobile.domain.model

data class PerfilHuesped(
    val id: Long,
    val usuario: String,
    val email: String,
    val persona: DatosPersonales?,
    val fotoUrl: String? = null
)

data class DatosPersonales(
    val id: Long?,
    val nombres: String,
    val apellidos: String,
    val tipoDocumento: String,
    val numeroDocumento: String,
    val telefono: String,
    val direccion: String
)
