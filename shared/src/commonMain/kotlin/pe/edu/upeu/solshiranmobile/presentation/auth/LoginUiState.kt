package pe.edu.upeu.solshiranmobile.presentation.auth

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val verContrasena: Boolean = false,
    val cargando: Boolean = false,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val error: String? = null,
)
