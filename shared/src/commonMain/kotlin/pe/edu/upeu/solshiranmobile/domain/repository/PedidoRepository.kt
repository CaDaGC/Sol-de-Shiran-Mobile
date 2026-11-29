package pe.edu.upeu.solshiranmobile.domain.repository

import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface PedidoRepository {
    suspend fun crear(sesion: Sesion, carrito: Carrito): PedidoConfirmado
}
