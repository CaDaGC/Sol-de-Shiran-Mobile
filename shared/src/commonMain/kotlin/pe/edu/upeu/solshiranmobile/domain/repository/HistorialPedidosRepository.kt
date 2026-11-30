package pe.edu.upeu.solshiranmobile.domain.repository

import pe.edu.upeu.solshiranmobile.domain.model.HistorialPedidos
import pe.edu.upeu.solshiranmobile.domain.model.PedidoDetalle
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface HistorialPedidosRepository {
    suspend fun consultar(sesion: Sesion, pagina: Int): HistorialPedidos
    suspend fun detalle(sesion: Sesion, idPedido: Long): PedidoDetalle
}
