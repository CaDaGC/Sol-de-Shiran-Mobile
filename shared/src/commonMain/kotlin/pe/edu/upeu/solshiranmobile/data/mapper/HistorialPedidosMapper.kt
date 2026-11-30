package pe.edu.upeu.solshiranmobile.data.mapper

import pe.edu.upeu.solshiranmobile.data.remote.dto.HistorialPedidosDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PedidoDetalleDto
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

fun PedidoDetalleDto.aDominio(): PedidoDetalle {
    if (idPedido <= 0 || !montoTotal.isFinite() || montoTotal < 0 ||
        montoTotal > MAX_TOTAL_PEDIDO_CENTIMOS / 100.0 || detalles.any {
            it.idProducto <= 0 || it.cantidad <= 0 || !it.precioUnitario.isFinite() ||
                !it.subtotal.isFinite() || it.precioUnitario < 0 || it.subtotal < 0 ||
                it.precioUnitario > MAX_TOTAL_PEDIDO_CENTIMOS / 100.0 ||
                it.subtotal > MAX_TOTAL_PEDIDO_CENTIMOS / 100.0
        }) throw ErrorAplicacion("El detalle recibido no es válido. Inténtalo nuevamente.")

    return PedidoDetalle(idPedido, codigoPedido, nombreRestaurante, nombreCabana,
        montoTotal.enCentimos(), estadoPedido, metodoPagoPresencial, estadoPago,
        fechaPedido, fechaEntrega, motivoRechazo, detalles.map {
            LineaPedido(it.nombreProducto, it.cantidad, it.precioUnitario.enCentimos(),
                it.subtotal.enCentimos(), it.observaciones)
        })
}
