package pe.edu.upeu.solshiranmobile.presentation.restaurantes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import pe.edu.upeu.solshiranmobile.domain.model.Restaurante

@Composable
fun RestaurantesScreen(viewModel: RestaurantesViewModel, abrirCarta: Boolean = false) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    val seleccion = estado.seleccion
    if (abrirCarta && seleccion != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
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
                        OutlinedButton(onClick = viewModel::volver) { Text("Volver a restaurantes") }
                    }
                }
            }
        } else {
            item {
                Text("Restaurantes disponibles", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Elige dónde pedir y recibe tu pedido en tu cabaña.", style = MaterialTheme.typography.bodyMedium)
            }
            if (estado.cargando) {
                item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
            estado.error?.let { mensaje ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(mensaje)
                            TextButton(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                        }
                    }
                }
            }
            estado.inicio?.let { inicio ->
                if (inicio.estadias.isEmpty()) {
                    item { Text("Aún no tienes reservas activas o no se ha registrado tu check-in. Regresa a Inicio para verificar tu estadía.") }
                } else {
                    item {
                        Card(Modifier.fillMaxWidth()) {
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
                                    Text(inicio.entrega?.nombreCabana ?: inicio.estadias.first().nombreCabana)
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
                                Button(onClick = { viewModel.elegir(restaurante.idRestaurante) }, enabled = estado.seleccionando == null) {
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

@Composable
private fun TarjetaRestaurante(restaurante: Restaurante, accion: (@Composable () -> Unit)? = null) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        SubcomposeAsyncImage(
            model = restaurante.imagenUrl,
            contentDescription = "Fotografía de " + restaurante.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            loading = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp)) } },
            error = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { Text("Imagen no disponible") } },
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(restaurante.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            restaurante.especialidad?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            restaurante.horarioAtencion?.takeIf { it.isNotBlank() }?.let {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text("Horario: 8 a. m. a 10 p. m.", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Entrega en tu cabaña", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                accion?.invoke()
            }
        }
    }
}
