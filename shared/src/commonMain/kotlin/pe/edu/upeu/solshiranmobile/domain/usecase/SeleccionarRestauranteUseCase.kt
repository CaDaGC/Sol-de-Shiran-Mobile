package pe.edu.upeu.solshiranmobile.domain.usecase
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.*

class SeleccionarRestauranteUseCase(private val autenticacion: AuthRepository, private val restaurantes: RestauranteRepository) {
    suspend operator fun invoke(idRestaurante: Long, idReserva: Long): SeleccionRestaurante {
        if (idRestaurante <= 0 || idReserva <= 0) throw ErrorAplicacion("Selecciona un restaurante y una cabaña válidos.")
        return conSesionCliente(autenticacion) { restaurantes.seleccionar(it, idRestaurante, idReserva) }
    }
}
