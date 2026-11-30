package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.mapper.aDominio
import pe.edu.upeu.solshiranmobile.data.remote.PedidoApiService
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.HistorialPedidosRepository

class HistorialPedidosRepositoryImpl(private val api: PedidoApiService) : HistorialPedidosRepository {
    override suspend fun consultar(sesion: Sesion, pagina: Int): HistorialPedidos = peticionSegura {
        val respuesta = api.historial(sesion.token, sesion.idUsuario, pagina)
        if (respuesta.pagina != pagina) throw ErrorAplicacion("No se pudo cargar la página solicitada. Inténtalo nuevamente.")
        respuesta.aDominio()
    }

    override suspend fun detalle(sesion: Sesion, idPedido: Long): PedidoDetalle = peticionSegura {
        val respuesta = api.detalle(sesion.token, idPedido)
        if (respuesta.idPedido != idPedido) throw ErrorAplicacion("El detalle recibido no corresponde al pedido.")
        respuesta.aDominio()
    }
}
