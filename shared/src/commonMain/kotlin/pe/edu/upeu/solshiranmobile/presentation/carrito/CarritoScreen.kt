package pe.edu.upeu.solshiranmobile.presentation.carrito

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.LineaCarrito
import pe.edu.upeu.solshiranmobile.domain.model.MAX_OBSERVACIONES_PEDIDO
import pe.edu.upeu.solshiranmobile.domain.model.MetodoPagoPresencial
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.presentation.components.IconoApp
import pe.edu.upeu.solshiranmobile.presentation.components.TipoIcono

@Composable
fun CarritoScreen(
    estado: CarritoUiState,
    entregaVigente: Boolean,
    verificandoEstadia: Boolean,
    cambiarCantidad: (Long, Boolean) -> Unit,
    cambiarObservaciones: (Long, String) -> Unit,
    elegirPago: (MetodoPagoPresencial) -> Unit,
    enviar: () -> Unit,
    irARestaurantes: () -> Unit
) {
    val confirmado = estado.confirmado
    val carrito = estado.carrito
    when {
        confirmado != null -> ConfirmacionPedido(confirmado, irARestaurantes)
        carrito == null -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconoApp(TipoIcono.CARRITO)
            Text("Tu carrito está vacío", style = MaterialTheme.typography.titleLarge)
            Text("Agrega productos de la carta de un restaurante.")
            Button(onClick = irARestaurantes) { Text("Ver restaurantes") }
        }
        else -> Column(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { DestinoEntrega(carrito) }
                item {
                    val unidad = if (carrito.cantidad == 1L) "producto" else "productos"
                    Text(
                        "Resumen del pedido · ${carrito.cantidad} $unidad",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(carrito.lineas, key = { it.idProducto }) { linea ->
                    TarjetaLinea(
                        linea,
                        estado.puedeEditar,
                        { cambiarCantidad(linea.idProducto, it) },
                        { cambiarObservaciones(linea.idProducto, it) }
                    )
                }
                item { MetodosPago(carrito.metodoPago, estado.puedeEditar, elegirPago) }
                item { TotalesPedido(carrito.totalCentimos) }
                if (verificandoEstadia) {
                    item { Text("Verificando la estadía…") }
                } else if (!entregaVigente) {
                    item {
                        Text(
                            "Para enviar el pedido, selecciona una reserva de entrega activa desde Restaurantes.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                if (estado.error != null) {
                    item { Text(estado.error, color = MaterialTheme.colorScheme.error) }
                }
                if (carrito.claveSolicitud != null && !estado.enviando) {
                    item {
                        Text("El envío está pendiente de confirmación. Reintenta para comprobar si el restaurante lo recibió.")
                    }
                }
            }
            Surface(tonalElevation = 2.dp) {
                Button(
                    onClick = enviar,
                    enabled = entregaVigente && carrito.metodoPago != null && !estado.enviando,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    if (estado.enviando) {
                        CircularProgressIndicator(
                            Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        when {
                            estado.enviando -> "Enviando pedido…"
                            carrito.claveSolicitud != null -> "Reintentar envío"
                            else -> "${mostrarSoles(carrito.totalCentimos)} · Enviar pedido a cabaña"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinoEntrega(carrito: Carrito) {
    TarjetaCarrito {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconoApp(TipoIcono.INICIO)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Entrega en ${carrito.entrega.nombreCabana}", style = MaterialTheme.typography.titleMedium)
                Text(carrito.entrega.nombreRestaurante, style = MaterialTheme.typography.bodyMedium)
                carrito.tiempoPreparacionMin?.let {
                    Text("Preparación estimada · $it min", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun TarjetaLinea(
    linea: LineaCarrito,
    editable: Boolean,
    cambiarCantidad: (Boolean) -> Unit,
    cambiarObservacion: (String) -> Unit
) {
    TarjetaCarrito {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            linea.imagenUrl?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp))
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(linea.nombre, style = MaterialTheme.typography.titleSmall)
                Text(mostrarSoles(linea.precioCentimos), color = MaterialTheme.colorScheme.primary)
            }
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.background) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { cambiarCantidad(false) },
                        enabled = editable,
                        modifier = Modifier.semantics { contentDescription = "Quitar una unidad de ${linea.nombre}" }
                    ) { Text("−") }
                    Text(linea.cantidad.toString())
                    IconButton(
                        onClick = { cambiarCantidad(true) },
                        enabled = editable && linea.cantidad < Int.MAX_VALUE,
                        modifier = Modifier.semantics { contentDescription = "Agregar una unidad de ${linea.nombre}" }
                    ) { Text("+") }
                }
            }
        }
        OutlinedTextField(
            value = linea.observaciones,
            onValueChange = cambiarObservacion,
            label = { Text("Observaciones") },
            placeholder = { Text("Ej. sin ají") },
            modifier = Modifier.fillMaxWidth(),
            enabled = editable,
            maxLines = 2,
            supportingText = if (linea.observaciones.length == MAX_OBSERVACIONES_PEDIDO) {
                { Text("Máximo de $MAX_OBSERVACIONES_PEDIDO caracteres") }
            } else null
        )
    }
}

@Composable
private fun MetodosPago(
    seleccionado: MetodoPagoPresencial?,
    editable: Boolean,
    elegirPago: (MetodoPagoPresencial) -> Unit
) {
    TarjetaCarrito {
        Text("Método de pago presencial", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup()) {
            MetodoPagoPresencial.entries.forEach { metodo ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(seleccionado == metodo, editable, Role.RadioButton) { elegirPago(metodo) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(selected = seleccionado == metodo, onClick = null, enabled = editable)
                    Text(metodo.etiqueta)
                }
            }
        }
    }
}

@Composable
private fun TotalesPedido(total: Long) {
    TarjetaCarrito {
        FilaImporte("Subtotal", mostrarSoles(total))
        FilaImporte("Envío a cabaña", "Gratis")
        HorizontalDivider()
        FilaImporte("Total", mostrarSoles(total), destacado = true)
    }
}

@Composable
private fun FilaImporte(etiqueta: String, importe: String, destacado: Boolean = false) {
    val estilo = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = estilo)
        Text(importe, style = estilo, color = if (destacado) MaterialTheme.colorScheme.primary else LocalContentColor.current)
    }
}

@Composable
private fun ConfirmacionPedido(pedido: PedidoConfirmado, irARestaurantes: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TarjetaCarrito {
            Text("Pedido enviado", style = MaterialTheme.typography.headlineSmall)
            Text(pedido.codigo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(pedido.nombreRestaurante)
            Text("Entrega en ${pedido.nombreCabana}")
            FilaImporte("Total", mostrarSoles(pedido.totalCentimos), destacado = true)
        }
        Button(onClick = irARestaurantes, modifier = Modifier.fillMaxWidth()) { Text("Volver a restaurantes") }
    }
}

@Composable
private fun TarjetaCarrito(contenido: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = contenido)
    }
}

private fun mostrarSoles(centimos: Long): String =
    "S/ ${centimos / 100}.${(centimos % 100).toString().padStart(2, '0')}"
