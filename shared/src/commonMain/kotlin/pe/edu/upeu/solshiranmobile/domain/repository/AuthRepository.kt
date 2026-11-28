package pe.edu.upeu.solshiranmobile.domain.repository

import kotlinx.coroutines.flow.StateFlow
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface AuthRepository {
    val sesion: StateFlow<Sesion?>
    suspend fun autenticar(correo: String, contrasena: String): Sesion
    suspend fun guardarSesion(sesion: Sesion)
    suspend fun recuperarSesion(): Sesion?
    suspend fun cerrarSesion()
}
