package pe.edu.upeu.solshiranmobile.data.repository
import pe.edu.upeu.solshiranmobile.data.remote.*
import pe.edu.upeu.solshiranmobile.data.mapper.*
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.RestauranteRepository

class RestauranteRepositoryImpl(private val api: RestauranteApiService, private val configuracion: ConfiguracionApi) : RestauranteRepository {
    override suspend fun consultar(sesion: Sesion, idReserva: Long?) = peticionSegura {
        api.consultar(sesion.token, idReserva).aInicio(configuracion.origen)
    }
    override suspend fun seleccionar(sesion: Sesion, idRestaurante: Long, idReserva: Long) = peticionSegura {
        val respuesta = api.seleccionar(sesion.token, idRestaurante, idReserva)
        if (respuesta.entrega.idReserva != idReserva || respuesta.restaurante.idRestaurante != idRestaurante) throw ErrorAplicacion("No se pudo confirmar el restaurante y la cabaña seleccionados.")
        SeleccionRestaurante(respuesta.entrega.aEstadia(), respuesta.restaurante.aRestaurante(configuracion.origen))
    }
}
