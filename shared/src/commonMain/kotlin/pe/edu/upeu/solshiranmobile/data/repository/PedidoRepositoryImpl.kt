package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.remote.PedidoApiService
import pe.edu.upeu.solshiranmobile.data.remote.dto.CrearPedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.DetallePedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.model.enCentimos
import pe.edu.upeu.solshiranmobile.domain.repository.PedidoRepository

class PedidoRepositoryImpl(private val api: PedidoApiService) : PedidoRepository {
    override suspend fun crear(sesion: Sesion, carrito: Carrito): PedidoConfirmado = peticionSegura {
        val respuesta = api.crear(
            sesion.token,
            CrearPedidoDto(
                claveSolicitud = checkNotNull(carrito.claveSolicitud),
                idRestaurante = carrito.entrega.idRestaurante,
                idReserva = carrito.entrega.idReserva,
                metodoPagoPresencial = checkNotNull(carrito.metodoPago).name,
                detalles = carrito.lineas.map {
                    DetallePedidoDto(it.idProducto, it.cantidad, it.observaciones.trim().ifEmpty { null })
                }
            )
        )
        PedidoConfirmado(
            respuesta.codigoPedido,
            respuesta.nombreRestaurante,
            respuesta.nombreCabana,
            respuesta.montoTotal.enCentimos()
        )
    }
}
