package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.remote.PedidoApiService
import pe.edu.upeu.solshiranmobile.data.remote.dto.CrearPedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.DetallePedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.PREFIJO_INDICACIONES_PEDIDO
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
                detalles = carrito.lineas.mapIndexed { indice, linea ->
                    // La API actual admite texto en los detalles. Enviar las indicaciones una sola vez.
                    val indicaciones = carrito.indicaciones.trim().takeIf { indice == 0 && it.isNotEmpty() }
                    DetallePedidoDto(
                        linea.idProducto,
                        linea.cantidad,
                        indicaciones?.let { PREFIJO_INDICACIONES_PEDIDO + it }
                            ?: linea.observaciones.trim().ifEmpty { null },
                    )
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
