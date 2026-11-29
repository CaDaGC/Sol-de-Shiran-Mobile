package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CrearPedidoDto(
    val claveSolicitud: String,
    val idRestaurante: Long,
    val idReserva: Long,
    val metodoPagoPresencial: String,
    val detalles: List<DetallePedidoDto>
)

@Serializable
data class DetallePedidoDto(val idProducto: Long, val cantidad: Int, val observaciones: String?)

@Serializable
data class PedidoConfirmadoDto(
    val codigoPedido: String,
    val nombreRestaurante: String,
    val nombreCabana: String,
    val montoTotal: Double
)
