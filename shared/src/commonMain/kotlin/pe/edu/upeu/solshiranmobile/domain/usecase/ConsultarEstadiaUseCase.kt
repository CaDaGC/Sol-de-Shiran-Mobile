package pe.edu.upeu.solshiranmobile.domain.usecase

import kotlin.time.Clock
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.EstadiaActiva
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.repository.EstadiaRepository

class ConsultarEstadiaUseCase(
    private val autenticacion: AuthRepository,
    private val estadias: EstadiaRepository,
) {
    suspend operator fun invoke(): EstadiaActiva {
        val sesion = autenticacion.sesion.value ?: throw ErrorAplicacion("Inicia sesión para consultar tu estadía.", true)
        if (!sesion.estaVigente(Clock.System.now().epochSeconds)) {
            autenticacion.cerrarSesion()
            throw ErrorAplicacion("Tu sesión expiró. Inicia sesión nuevamente.", true)
        }
        try {
            return estadias.consultar(sesion)
        } catch (error: ErrorAplicacion) {
            if (error.requiereLogin) autenticacion.cerrarSesion()
            throw error
        }
    }
}
