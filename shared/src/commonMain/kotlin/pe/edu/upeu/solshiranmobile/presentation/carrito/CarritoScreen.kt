package pe.edu.upeu.solshiranmobile.presentation.carrito

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.LineaCarrito
import pe.edu.upeu.solshiranmobile.domain.model.maxIndicacionesPedido
import pe.edu.upeu.solshiranmobile.domain.model.MetodoPagoPresencial
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.presentation.components.IconoApp
import pe.edu.upeu.solshiranmobile.presentation.components.TipoIcono

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    estado: CarritoUiState,
    entregaVigente: Boolean,
    verificandoEstadia: Boolean,
    verificarEstadia: () -> Unit,
    cambiarCantidad: (Long, Boolean) -> Unit,
    cambiarIndicaciones: (String) -> Unit,
    elegirPago: (MetodoPagoPresencial) -> Unit,
    enviar: () -> Unit,
    irARestaurantes: () -> Unit,
    reservaNoVigente: Boolean,
    descartarPendiente: () -> Unit,
    verPedidos: () -> Unit,
    cerrarConfirmacion: () -> Unit,
    puedeIrARestaurantes: Boolean,
) {
    val confirmado = estado.confirmado
    val carrito = estado.carrito
    val puedeDescartar = reservaNoVigente && !estado.enviando && carrito?.claveSolicitud != null
    val metodoPago = carrito?.metodoPago
    val puedeEnviar = carrito != null && entregaVigente && metodoPago != null && !estado.enviando
    var confirmarEnvio by rememberSaveable { mutableStateOf(false) }
    if (confirmarEnvio && carrito != null && metodoPago != null && carrito.claveSolicitud == null) {
        RevisionPedido(
            carrito = carrito,
            metodoPago = metodoPago,
            puedeEnviar = puedeEnviar,
            cerrar = { confirmarEnvio = false },
            enviar = {
                confirmarEnvio = false
                enviar()
            },
        )
    }
    if (confirmado != null) {
        ConfirmacionPedido(
            pedido = confirmado,
            puedeIrARestaurantes = puedeIrARestaurantes,
            cerrar = cerrarConfirmacion,
            verPedidos = {
                cerrarConfirmacion()
                verPedidos()
            },
            irARestaurantes = irARestaurantes,
        )
    }
    var confirmarDescarte by rememberSaveable(carrito?.claveSolicitud) { mutableStateOf(false) }
    if (confirmarDescarte && puedeDescartar) {
        AlertDialog(
            onDismissRequest = { confirmarDescarte = false },
            title = { Text("¿Vaciar el carrito?") },
            text = { Text("Se eliminará el carrito de este dispositivo. Si el restaurante recibió el pedido, seguirá en tu historial.") },
            confirmButton = {
                Button(onClick = {
                    confirmarDescarte = false
                    descartarPendiente()
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Vaciar carrito")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmarDescarte = false }) { Text("Conservar carrito") }
            },
        )
    }
    PullToRefreshBox(
        isRefreshing = verificandoEstadia,
        onRefresh = verificarEstadia,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            carrito == null -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconoApp(TipoIcono.CARRITO)
                Text("Tu carrito está vacío", style = MaterialTheme.typography.titleLarge)
                Text("Agrega productos de la carta de un restaurante.")
                Button(onClick = irARestaurantes, shape = MaterialTheme.shapes.medium) {
                    Text(if (puedeIrARestaurantes) "Ver restaurantes" else "Volver al inicio")
                }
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
                            { cambiarCantidad(linea.idProducto, it) }
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = carrito.indicaciones,
                            onValueChange = cambiarIndicaciones,
                            label = { Text("Indicaciones") },
                            placeholder = { Text("Ej. avisar al llegar a la cabaña") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = estado.puedeEditar,
                            maxLines = 3,
                            supportingText = {
                                Text("Opcional · Para todo el pedido · ${carrito.indicaciones.length}/$maxIndicacionesPedido")
                            },
                        )
                    }
                    item { MetodosPago(carrito.metodoPago, estado.puedeEditar, elegirPago) }
                    item { TotalesPedido(carrito.totalCentimos) }
                    if (verificandoEstadia) {
                        item { Text("Verificando la estadía…") }
                    } else if (!entregaVigente && !puedeDescartar) {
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
                    if (puedeDescartar) {
                        item {
                            Text(
                                "La reserva de entrega ya no está activa. Revisa tu historial para saber si el restaurante recibió el pedido.",
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            OutlinedButton(
                                onClick = verPedidos,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp),
                                shape = MaterialTheme.shapes.medium,
                            ) { Text("Ver historial de pedidos") }
                        }
                    } else if (carrito.claveSolicitud != null && !estado.enviando) {
                        item {
                            Text("El envío está pendiente de confirmación. Reintenta para comprobar si el restaurante lo recibió.")
                        }
                    }
                }
                Surface(tonalElevation = 2.dp) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (entregaVigente && carrito.metodoPago == null) {
                            Text(
                                "Elige un método de pago para enviar el pedido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Button(
                            onClick = {
                                when {
                                    puedeDescartar -> confirmarDescarte = true
                                    carrito.claveSolicitud != null -> enviar()
                                    else -> confirmarEnvio = true
                                }
                            },
                            enabled = puedeDescartar || puedeEnviar,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            if (estado.enviando) {
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    color = LocalContentColor.current,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                when {
                                    puedeDescartar -> "Vaciar carrito"
                                    estado.enviando -> "Enviando pedido…"
                                    carrito.claveSolicitud != null -> "Reintentar envío"
                                    else -> "Enviar pedido a mi cabaña"
                                }
                            )
                        }
                    }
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
    cambiarCantidad: (Boolean) -> Unit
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
private fun RevisionPedido(
    carrito: Carrito,
    metodoPago: MetodoPagoPresencial,
    puedeEnviar: Boolean,
    cerrar: () -> Unit,
    enviar: () -> Unit,
) {
    DialogoPedido(cerrar) {
        Text("¿Todo listo para pedir?", style = MaterialTheme.typography.headlineSmall)
        Text("Revisa tu pedido antes de enviarlo.", textAlign = TextAlign.Center)
        ResumenDialogoPedido {
            val unidad = if (carrito.cantidad == 1L) "producto" else "productos"
            Text("Entrega en ${carrito.entrega.nombreCabana}", style = MaterialTheme.typography.titleMedium)
            Text("${carrito.cantidad} $unidad")
            Text("Pago presencial · ${metodoPago.etiqueta}")
            HorizontalDivider()
            FilaImporte("Total", mostrarSoles(carrito.totalCentimos), destacado = true)
        }
        Button(
            onClick = enviar,
            enabled = puedeEnviar,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Confirmar y enviar") }
        OutlinedButton(
            onClick = cerrar,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Seguir revisando") }
    }
}

@Composable
private fun ConfirmacionPedido(
    pedido: PedidoConfirmado,
    puedeIrARestaurantes: Boolean,
    cerrar: () -> Unit,
    verPedidos: () -> Unit,
    irARestaurantes: () -> Unit,
) {
    DialogoPedido(cerrar) {
        val colores = MaterialTheme.colorScheme
        Surface(shape = CircleShape, color = colores.primaryContainer, contentColor = colores.onPrimaryContainer) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Text("✓", style = MaterialTheme.typography.headlineSmall)
            }
        }
        Text("¡Pedido enviado!", style = MaterialTheme.typography.headlineSmall)
        Text("El restaurante recibió tu pedido.", textAlign = TextAlign.Center)
        ResumenDialogoPedido {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(pedido.codigo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colores.secondaryContainer,
                    contentColor = colores.onSecondaryContainer,
                ) {
                    Text("Registrado", Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Text(pedido.nombreRestaurante)
            Text("Entrega en ${pedido.nombreCabana}")
            HorizontalDivider()
            FilaImporte("Total", mostrarSoles(pedido.totalCentimos), destacado = true)
        }
        Button(
            onClick = verPedidos,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Ver mis pedidos") }
        OutlinedButton(
            onClick = irARestaurantes,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text(if (puedeIrARestaurantes) "Volver a restaurantes" else "Volver al inicio") }
    }
}

@Composable
private fun DialogoPedido(cerrar: () -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = cerrar) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.widthIn(max = 400.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = contenido,
            )
        }
    }
}

@Composable
private fun ResumenDialogoPedido(contenido: @Composable ColumnScope.() -> Unit) {
    val colores = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colores.primaryContainer,
        contentColor = colores.onPrimaryContainer,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = contenido)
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
