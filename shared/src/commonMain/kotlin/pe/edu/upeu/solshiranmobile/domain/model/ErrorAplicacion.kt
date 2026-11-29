package pe.edu.upeu.solshiranmobile.domain.model

class ErrorAplicacion(
    val mensajeUsuario: String,
    val requiereLogin: Boolean = false,
    val estadoHttp: Int? = null,
) : Exception(mensajeUsuario)
