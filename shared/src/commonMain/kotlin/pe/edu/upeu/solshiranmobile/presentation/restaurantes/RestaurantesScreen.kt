package pe.edu.upeu.solshiranmobile.presentation.restaurantes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import pe.edu.upeu.solshiranmobile.domain.model.Restaurante

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantesScreen(
    viewModel: RestaurantesViewModel,
    abrirCarta: Boolean = false,
    abrirCatalogo: (() -> Unit)? = null,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    val seleccion = estado.seleccion
    if (abrirCarta && seleccion != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    PullToRefreshBox(
        isRefreshing = estado.cargando,
        onRefresh = { if (!estado.cargando && estado.seleccionando == null) viewModel.cargar() },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (seleccion != null) {
                item {
                    TarjetaRestaurante(seleccion.restaurante)
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Restaurante seleccionado", style = MaterialTheme.typography.titleMedium)
                            Text("Entrega en: " + seleccion.entrega.nombreCabana)
                            Text("Reserva " + seleccion.entrega.codigoReserva)
                            Text("La carta y la selección de productos estarán disponibles en la siguiente etapa.")
                            if (abrirCatalogo != null) {
                                Button(onClick = abrirCatalogo, modifier = Modifier.fillMaxWidth()) {
                                    Text("Abrir carta y hacer un pedido")
                                }
                            }
                            OutlinedButton(onClick = viewModel::volver) { Text("Volver a restaurantes") }
                        }
                    }
                }
            } else {
                item {
                    Text("Elige dónde pedir y recibe tu pedido en tu cabaña.", style = MaterialTheme.typography.bodyLarge)
                    HorizontalDivider(
                        Modifier.padding(top = 12.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                }
                if (estado.cargando) {
                    item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                }
                estado.error?.let { mensaje ->
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(mensaje)
                                OutlinedButton(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                            }
                        }
                    }
                }
                estado.inicio?.let { inicio ->
                    if (inicio.estadias.isEmpty()) {
                        item { Text("Aún no tienes reservas activas o no se ha registrado tu check-in. Regresa a Inicio para verificar tu estadía.") }
                    } else {
                        item {
                            Card(
                                Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Cabaña de entrega", style = MaterialTheme.typography.titleMedium)
                                    if (inicio.estadias.size > 1) {
                                        Text("Selecciona la cabaña antes de elegir un restaurante.")
                                        inicio.estadias.forEach { estadia ->
                                            OutlinedButton(onClick = { viewModel.cargar(estadia.idReserva) }, modifier = Modifier.fillMaxWidth(), enabled = estado.seleccionando == null) {
                                                Column(Modifier.fillMaxWidth()) {
                                                    Text((if (inicio.entrega?.idReserva == estadia.idReserva) "✓ " else "") + estadia.nombreCabana)
                                                    Text("Reserva " + estadia.codigoReserva, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            inicio.entrega?.nombreCabana ?: inicio.estadias.first().nombreCabana,
                                            style = MaterialTheme.typography.titleLarge,
                                        )
                                        Text("Reserva " + inicio.estadias.first().codigoReserva, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        if (inicio.entrega != null) {
                            item { Text("Disponibles (" + inicio.restaurantes.size + ")", style = MaterialTheme.typography.titleMedium) }
                            if (inicio.restaurantes.isEmpty()) item { Text("Por ahora no hay restaurantes disponibles.") }
                            items(inicio.restaurantes, key = { it.idRestaurante }) { restaurante ->
                                TarjetaRestaurante(restaurante) {
                                    if (abrirCatalogo != null) {
                                        Button(onClick = abrirCatalogo) { Text("Ver carta y pedir") }
                                    } else Button(onClick = { viewModel.elegir(restaurante.idRestaurante) }, enabled = estado.seleccionando == null) {
                                        if (estado.seleccionando == restaurante.idRestaurante) {
                                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Text("Ver carta")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRestaurante(restaurante: Restaurante, accion: (@Composable () -> Unit)? = null) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        SubcomposeAsyncImage(
            model = restaurante.imagenUrl,
            contentDescription = "Fotografía de " + restaurante.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.85f),
            loading = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp)) } },
            error = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { Text("Imagen no disponible") } },
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(restaurante.nombre, style = MaterialTheme.typography.headlineSmall)
            restaurante.especialidad?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            restaurante.horarioAtencion?.takeIf { it.isNotBlank() }?.let {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text("Horario: 8 a. m. a 10 p. m.", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Entrega en tu cabaña", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                accion?.invoke()
            }
        }
    }
}
