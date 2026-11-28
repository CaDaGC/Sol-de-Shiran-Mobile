package pe.edu.upeu.solshiranmobile.fixtures

import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

fun sesionPrueba(rol: String = "CLIENTE", expiraEn: Long = Clock.System.now().epochSeconds + 3600) =
    Sesion("token-de-prueba", 7, "Huésped", "cliente@example.com", rol, expiraEn)

class FakeAuthRepository : AuthRepository {
    override val sesion = MutableStateFlow<Sesion?>(null)
    var guardada: Sesion? = null
    var respuesta = sesionPrueba()
    var llamadas = 0
    var error: Exception? = null
    var alAutenticar: (suspend () -> Sesion)? = null
    override suspend fun autenticar(correo: String, contrasena: String): Sesion {
        llamadas++
        error?.let { throw it }
        return alAutenticar?.invoke() ?: respuesta
    }
    override suspend fun guardarSesion(sesion: Sesion) { guardada = sesion; this.sesion.value = sesion }
    override suspend fun recuperarSesion(): Sesion? { sesion.value = guardada; return guardada }
    override suspend fun cerrarSesion() { guardada = null; sesion.value = null }
}
