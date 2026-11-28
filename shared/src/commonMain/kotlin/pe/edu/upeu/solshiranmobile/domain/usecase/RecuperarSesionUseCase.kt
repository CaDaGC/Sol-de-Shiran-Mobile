package pe.edu.upeu.solshiranmobile.domain.usecase

import kotlin.time.Clock
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

class RecuperarSesionUseCase(private val repositorio: AuthRepository) {
    suspend operator fun invoke(): Sesion? {
        val sesion = repositorio.recuperarSesion() ?: return null
        if (sesion.rol != "CLIENTE" || !sesion.estaVigente(Clock.System.now().epochSeconds)) {
            repositorio.cerrarSesion()
            throw ErrorAplicacion("Tu sesión expiró. Inicia sesión nuevamente.", requiereLogin = true)
        }
        return sesion
    }
}
