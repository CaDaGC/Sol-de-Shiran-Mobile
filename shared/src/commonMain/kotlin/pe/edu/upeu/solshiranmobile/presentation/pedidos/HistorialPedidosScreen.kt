package pe.edu.upeu.solshiranmobile.presentation.pedidos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.edu.upeu.solshiranmobile.domain.model.PedidoResumen
import pe.edu.upeu.solshiranmobile.domain.model.PedidoDetalle
import pe.edu.upeu.solshiranmobile.presentation.components.IconoApp
import pe.edu.upeu.solshiranmobile.presentation.components.TipoIcono

@Composable
fun HistorialPedidosScreen(modelo: HistorialPedidosViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { modelo.cargar() }
    if (estado.pedidoAbierto != null) {
        DetallePedidoContenido(estado, modelo::cerrarDetalle, modelo::actualizarDetalle)
    } else {
        HistorialPedidosContenido(estado, modelo::cargar, modelo::reintentar, modelo::abrirDetalle)
    }
}

@Composable
internal fun HistorialPedidosContenido(estado: HistorialPedidosUiState, cargar: (Int) -> Unit,
                                      reintentar: () -> Unit, abrirDetalle: (Long) -> Unit) {
    val historial = estado.historial
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tu historial", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(historial?.let { "${it.totalElementos} pedidos realizados" } ?: "Tus pedidos en un solo lugar",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { cargar(0) }, enabled = !estado.cargando) { Text("Actualizar") }
            }
        }
        if (estado.cargando) item {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Consultando tus pedidos…", style = MaterialTheme.typography.bodySmall)
        }
        estado.error?.let { error -> item {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error)
                    if (historial != null) Text("Se conserva la última consulta. Reintenta para confirmar los datos actuales.",
                        style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = reintentar, enabled = !estado.cargando) { Text("Reintentar") }
                }
            }
        } }
        if (!estado.cargando && estado.error == null && historial?.pedidos?.isEmpty() == true) item {
            OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconoApp(TipoIcono.PEDIDOS)
                    Text("Aún no tienes pedidos", style = MaterialTheme.typography.titleMedium)
                    Text("Cuando envíes un pedido desde el carrito, podrás consultarlo aquí.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        items(historial?.pedidos.orEmpty(), key = { it.id }) { pedido ->
            ResumenPedidoCard(pedido) { abrirDetalle(pedido.id) }
        }
        if (historial != null && historial.totalPaginas > 1) item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { cargar(historial.pagina - 1) }, enabled = !estado.cargando && !historial.primera) { Text("Anterior") }
                Text("${historial.pagina + 1} / ${historial.totalPaginas}", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { cargar(historial.pagina + 1) }, enabled = !estado.cargando && !historial.ultima) { Text("Siguiente") }
            }
        }
    }
}

@Composable
private fun ResumenPedidoCard(pedido: PedidoResumen, abrir: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    OutlinedCard(onClick = abrir, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colores.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = colores.surfaceContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(pedido.codigo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            val rechazado = pedido.estado == "RECHAZADO"
            Surface(shape = RoundedCornerShape(8.dp),
                color = if (rechazado) colores.errorContainer else colores.primaryContainer,
                contentColor = if (rechazado) colores.onErrorContainer else colores.onPrimaryContainer) {
                Text(etiquetaEstado(pedido.estado), Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
            }
            Text(pedido.restaurante, style = MaterialTheme.typography.titleSmall)
            Text(fechaPedidoLegible(pedido.fecha), style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
            Text("Entrega: ${pedido.cabana}", style = MaterialTheme.typography.bodyMedium)
            if (rechazado && !pedido.motivoRechazo.isNullOrBlank()) Text(pedido.motivoRechazo,
                style = MaterialTheme.typography.bodySmall, color = colores.error)
            HorizontalDivider(color = colores.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(when(pedido.metodoPago) { "YAPE_PLIN" -> "Yape / Plin"; "EFECTIVO" -> "Efectivo"; "TARJETA_POS" -> "Tarjeta POS"; else -> "Pago presencial" },
                        style = MaterialTheme.typography.bodySmall)
                    Text(when(pedido.estadoPago) { "PAGADO" -> "Pagado"; "PENDIENTE" -> "Pago pendiente"; else -> "Pago por confirmar" },
                        style = MaterialTheme.typography.labelSmall, color = colores.onSurfaceVariant)
                }
                Text(montoPedido(pedido.totalCentimos),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colores.primary)
            }
            Text("Toca para ver el detalle y seguimiento", style = MaterialTheme.typography.labelSmall,
                color = colores.primary)
        }
    }
}

@Composable
private fun DetallePedidoContenido(estado: HistorialPedidosUiState, volver: () -> Unit, actualizar: () -> Unit) {
    val pedido = estado.detalle
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = volver) { Text("‹ Volver a mis pedidos") }
                TextButton(onClick = actualizar, enabled = !estado.cargandoDetalle) { Text("Actualizar") }
            }
        }
        if (estado.cargandoDetalle) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        estado.errorDetalle?.let { error -> item {
            Text(error, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = actualizar, enabled = !estado.cargandoDetalle) { Text("Reintentar") }
        } }
        if (pedido != null) {
            item {
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(pedido.codigo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(pedido.restaurante, style = MaterialTheme.typography.titleMedium)
                        Text("${fechaPedidoLegible(pedido.fecha)} · ${etiquetaEstado(pedido.estado)}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider()
                        SeguimientoPedido(pedido)
                    }
                }
            }
            item {
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Detalle del pedido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        pedido.lineas.forEach { linea ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${linea.cantidad} × ${linea.nombre}", modifier = Modifier.weight(1f))
                                Text(montoPedido(linea.subtotalCentimos))
                            }
                            linea.observaciones?.takeIf { it.isNotBlank() }?.let {
                                Text("Nota: $it", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Método de pago", style = MaterialTheme.typography.labelMedium)
                                Text(etiquetaMetodoPago(pedido.metodoPago))
                                Text(etiquetaEstadoPago(pedido.estadoPago), style = MaterialTheme.typography.bodySmall)
                            }
                            Column {
                                Text("Total", style = MaterialTheme.typography.labelMedium)
                                Text(montoPedido(pedido.totalCentimos), color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider()
                        Text("Entregar en: ${pedido.cabana}")
                        pedido.fechaEntrega?.let { Text("Entregado: ${fechaPedidoLegible(it)}") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeguimientoPedido(pedido: PedidoDetalle) {
    if (pedido.estado == "RECHAZADO") {
        Text("Pedido rechazado", color = MaterialTheme.colorScheme.error)
        pedido.motivoRechazo?.let { Text("Motivo: $it") }
        return
    }
    val pasos = listOf("NUEVO", "EN_PREPARACION", "EN_ENTREGA", "FINALIZADO")
    val indice = pasos.indexOf(pedido.estado)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        pasos.forEachIndexed { posicion, paso ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = RoundedCornerShape(50),
                    color = if (posicion <= indice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(if (posicion < indice) "✓" else "●", Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = if (posicion <= indice) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(etiquetaEstado(paso), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    Text("Estado: ${mensajeEstadoPedido(pedido.estado)}", style = MaterialTheme.typography.bodyMedium)
    if (indice == -1) Text("Estado por confirmar: ${pedido.estado}")
}

private fun mensajeEstadoPedido(estado: String) = when (estado) {
    "NUEVO" -> "El restaurante recibió tu pedido."
    "EN_PREPARACION" -> "Tu pedido se está preparando en la cocina del restaurante."
    "EN_ENTREGA" -> "Tu pedido está en camino a la cabaña."
    "FINALIZADO" -> "Tu pedido fue entregado."
    else -> "Consulta el estado actualizado de tu pedido."
}

private fun montoPedido(centimos: Long) = "S/ ${centimos / 100}.${(centimos % 100).toString().padStart(2, '0')}"

private fun etiquetaMetodoPago(metodo: String) = when (metodo) {
    "YAPE_PLIN" -> "Yape / Plin"
    "EFECTIVO" -> "Efectivo"
    "TARJETA_POS" -> "Tarjeta POS"
    else -> "Pago presencial"
}

private fun etiquetaEstadoPago(estado: String) = when (estado) {
    "PAGADO" -> "Pagado"
    "PENDIENTE" -> "Pendiente"
    else -> "Por confirmar"
}

internal fun etiquetaEstado(estado: String) = when(estado) {
    "NUEVO" -> "Recibido"
    "EN_PREPARACION" -> "En preparación"
    "EN_ENTREGA" -> "En camino"
    "FINALIZADO" -> "Entregado"
    "RECHAZADO" -> "Rechazado"
    else -> "Estado por confirmar"
}

internal fun fechaPedidoLegible(fecha: String): String {
    val partes = Regex("^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2})").find(fecha)?.groupValues ?: return fecha
    return "${partes[3]}/${partes[2]}/${partes[1]} · ${partes[4]}:${partes[5]}"
}
