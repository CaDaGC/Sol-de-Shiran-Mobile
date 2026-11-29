package pe.edu.upeu.solshiranmobile.domain.model

data class PedidoResumen(
    val id: Long,
    val codigo: String,
    val restaurante: String,
    val cabana: String,
    val totalCentimos: Long,
    val estado: String,
    val metodoPago: String,
    val estadoPago: String,
    val fecha: String,
    val motivoRechazo: String?
)

data class HistorialPedidos(
    val pedidos: List<PedidoResumen>,
    val pagina: Int,
    val totalElementos: Long,
    val totalPaginas: Int,
    val primera: Boolean,
    val ultima: Boolean
)
