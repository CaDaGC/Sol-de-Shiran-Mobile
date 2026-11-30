package pe.edu.upeu.solshiranmobile.domain.model

import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

enum class MetodoPagoPresencial(val etiqueta: String) {
    YAPE_PLIN("Yape / Plin"),
    EFECTIVO("Efectivo"),
    TARJETA_POS("Tarjeta POS")
}

@Serializable
data class EntregaPedido(
    val idRestaurante: Long,
    val nombreRestaurante: String,
    val idReserva: Long,
    val nombreCabana: String
)

@Serializable
data class LineaCarrito(
    val idProducto: Long,
    val nombre: String,
    val imagenUrl: String?,
    val precioCentimos: Long,
    val tiempoPreparacionMin: Int?,
    val cantidad: Int = 1,
    val observaciones: String = ""
) {
    val subtotalCentimos: Long get() = precioCentimos * cantidad
}

@Serializable
data class Carrito(
    val entrega: EntregaPedido,
    val lineas: List<LineaCarrito>,
    val metodoPago: MetodoPagoPresencial? = null,
    val claveSolicitud: String? = null,
    val indicaciones: String = ""
) {
    val cantidad: Long get() = lineas.sumOf { it.cantidad.toLong() }
    val totalCentimos: Long get() = lineas.sumOf { it.subtotalCentimos }
    val tiempoPreparacionMin: Int?
        get() = lineas.mapNotNull { it.tiempoPreparacionMin?.takeIf { minutos -> minutos > 0 } }.maxOrNull()
}

@Serializable
data class PedidoConfirmado(
    val codigo: String,
    val nombreRestaurante: String,
    val nombreCabana: String,
    val totalCentimos: Long
)

internal const val MAX_LINEAS_PEDIDO = 100
internal const val PREFIJO_INDICACIONES_PEDIDO = "Indicaciones del pedido: "
internal val maxIndicacionesPedido = 255 - PREFIJO_INDICACIONES_PEDIDO.length
internal const val MAX_TOTAL_PEDIDO_CENTIMOS = 9_999_999_999L

internal fun Double.enCentimos(): Long = (this * 100).roundToLong()
