package pe.edu.upeu.solshiranmobile.domain.model

data class Sesion(
    val token: String,
    val idUsuario: Long,
    val nombreUsuario: String,
    val correo: String,
    val rol: String,
    val expiraEn: Long,
) {
    fun estaVigente(ahora: Long): Boolean = token.isNotBlank() && idUsuario > 0 && expiraEn > ahora
}
