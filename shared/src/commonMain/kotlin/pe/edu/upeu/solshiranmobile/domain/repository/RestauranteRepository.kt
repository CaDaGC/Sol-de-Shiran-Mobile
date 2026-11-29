package pe.edu.upeu.solshiranmobile.domain.repository
import pe.edu.upeu.solshiranmobile.domain.model.*

interface RestauranteRepository {
    suspend fun consultar(sesion: Sesion, idReserva: Long?): InicioRestaurantes
    suspend fun seleccionar(sesion: Sesion, idRestaurante: Long, idReserva: Long): SeleccionRestaurante
}
