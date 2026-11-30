package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HistorialPedidosDto(
    val pedidos: List<PedidoResumenDto>,
    val pagina: Int,
    val tamanio: Int,
    val totalElementos: Long,
    val totalPaginas: Int,
    val primera: Boolean,
    val ultima: Boolean
)

@Serializable
data class PedidoResumenDto(
    val idPedido: Long,
    val codigoPedido: String,
    val nombreRestaurante: String,
    val nombreCabana: String,
    val montoTotal: Double,
    val estadoPedido: String,
    val metodoPagoPresencial: String,
    val estadoPago: String,
    val fechaPedido: String,
    val motivoRechazo: String? = null
)

@Serializable
data class PedidoDetalleDto(
    val idPedido: Long,
    val codigoPedido: String,
    val idRestaurante: Long,
    val nombreRestaurante: String,
    val idReserva: Long,
    val nombreCabana: String,
    val nombreHuesped: String,
    val montoTotal: Double,
    val estadoPedido: String,
    val metodoPagoPresencial: String,
    val estadoPago: String,
    val fechaPedido: String,
    val fechaEntrega: String? = null,
    val motivoRechazo: String? = null,
    val detalles: List<LineaPedidoDto>
)

@Serializable
data class LineaPedidoDto(
    val idProducto: Long,
    val nombreProducto: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val subtotal: Double,
    val observaciones: String? = null
)
