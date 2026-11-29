package pe.edu.upeu.solshiranmobile.domain.usecase
import kotlin.time.Clock
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.*

class ConsultarRestaurantesUseCase(private val autenticacion: AuthRepository, private val restaurantes: RestauranteRepository) {
    suspend operator fun invoke(idReserva: Long? = null): InicioRestaurantes = conSesionCliente(autenticacion) { restaurantes.consultar(it, idReserva) }
}
internal suspend fun <T> conSesionCliente(autenticacion: AuthRepository, accion: suspend (Sesion) -> T): T {
    val sesion = autenticacion.sesion.value ?: throw ErrorAplicacion("Inicia sesión nuevamente.", true)
    if (!sesion.estaVigente(Clock.System.now().epochSeconds) || sesion.rol != "CLIENTE") {
        autenticacion.cerrarSesion()
        throw ErrorAplicacion("Tu sesión expiró. Inicia sesión nuevamente.", true)
    }
    try { return accion(sesion) }
    catch (error: ErrorAplicacion) {
        if (error.requiereLogin) autenticacion.cerrarSesion()
        throw error
    }
}
