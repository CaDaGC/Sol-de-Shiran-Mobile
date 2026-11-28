package pe.edu.upeu.solshiranmobile.domain.usecase

import kotlin.time.Clock
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

class IniciarSesionUseCase(private val repositorio: AuthRepository) {
    suspend operator fun invoke(correo: String, contrasena: String): Sesion {
        if (correo.isBlank() || contrasena.isBlank()) throw ErrorAplicacion("Ingresa tu correo y contraseña.")
        val sesion = repositorio.autenticar(correo.trim(), contrasena)
        if (sesion.rol != "CLIENTE") {
            throw ErrorAplicacion("Esta aplicación es exclusiva para huéspedes con una cuenta de cliente. El personal debe ingresar desde la web.")
        }
        if (!sesion.estaVigente(Clock.System.now().epochSeconds)) throw ErrorAplicacion("La sesión recibida ya venció. Revisa la hora de tu dispositivo e inténtalo nuevamente.")
        repositorio.guardarSesion(sesion)
        return sesion
    }
}
