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
