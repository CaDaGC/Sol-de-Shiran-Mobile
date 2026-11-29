package pe.edu.upeu.solshiranmobile.data.mapper

import pe.edu.upeu.solshiranmobile.data.remote.dto.HistorialPedidosDto
import pe.edu.upeu.solshiranmobile.domain.model.*

fun HistorialPedidosDto.aDominio(): HistorialPedidos {
    if (pagina < 0 || tamanio <= 0 || totalElementos < 0 || totalPaginas < 0 ||
        pedidos.any { it.idPedido <= 0 || !it.montoTotal.isFinite() || it.montoTotal < 0 ||
            it.montoTotal > MAX_TOTAL_PEDIDO_CENTIMOS / 100.0 }) {
        throw ErrorAplicacion("El historial recibido no es válido. Inténtalo nuevamente.")
    }
    return HistorialPedidos(pedidos.map {
        PedidoResumen(it.idPedido, it.codigoPedido, it.nombreRestaurante, it.nombreCabana,
            it.montoTotal.enCentimos(), it.estadoPedido, it.metodoPagoPresencial,
            it.estadoPago, it.fechaPedido, it.motivoRechazo)
    }, pagina, totalElementos, totalPaginas, primera, ultima)
}
