package pe.edu.upeu.solshiranmobile.presentation.carta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import java.util.Locale
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.domain.model.TipoCarta
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital

@Composable
fun CartaDigitalScreen(ruta: CartaDigital, onVolver: () -> Unit) {
    val viewModel = koinViewModel<CartaDigitalViewModel>(parameters = { parametersOf(ruta) })
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val error = estado.error
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                ruta.nombreRestaurante,
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        if (estado.categorias.isNotEmpty()) {
            item { FiltrosCarta(estado, viewModel::filtrar) }
        }
        when {
            estado.cargando -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            error != null -> item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val volver = error.estadoHttp == 403 || error.estadoHttp == 409
                        val mensaje = when (error.estadoHttp) {
                            403 -> "Necesitas una estadía activa para consultar la carta."
                            409 -> "Selecciona la cabaña de tu estadía para consultar la carta."
                            else -> error.mensajeUsuario
                        }
                        Text(mensaje)
                        if (volver) {
                            OutlinedButton(onClick = onVolver) { Text("Volver a restaurantes") }
                        } else {
                            OutlinedButton(onClick = viewModel::reintentar) { Text("Reintentar") }
                        }
                    }
                }
            }
            estado.productos.isEmpty() -> item {
                Text(
                    if (estado.idCategoria == null && estado.tipo == null) {
                        "Este restaurante aún no tiene productos en su carta."
                    } else {
                        "No hay productos para los filtros seleccionados."
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            else -> items(estado.productos, key = { it.id }) { producto ->
                TarjetaProductoCarta(producto)
            }
        }
    }
}

@Composable
private fun FiltrosCarta(
    estado: CartaDigitalUiState,
    filtrar: (Long?, TipoCarta?) -> Unit
) {
    val categorias = estado.categorias.filter { estado.tipo == null || it.tipo == estado.tipo }
    Column {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = estado.tipo == null,
                    onClick = { filtrar(estado.idCategoria, null) },
                    label = { Text("Todos los tipos") }
                )
            }
            items(TipoCarta.entries, key = { it.name }) { tipo ->
                FilterChip(
                    selected = estado.tipo == tipo,
                    onClick = {
                        val categoria = estado.categorias.firstOrNull { it.id == estado.idCategoria && it.tipo == tipo }
                        filtrar(categoria?.id, tipo)
                    },
                    label = { Text(if (tipo == TipoCarta.COMIDA) "Comidas" else "Bebidas") }
                )
            }
        }
        if (categorias.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = estado.idCategoria == null,
                        onClick = { filtrar(null, estado.tipo) },
                        label = { Text("Todas las categorías") }
                    )
                }
                items(categorias, key = { it.id }) { categoria ->
                    FilterChip(
                        selected = estado.idCategoria == categoria.id,
                        onClick = { filtrar(categoria.id, estado.tipo) },
                        label = { Text(categoria.nombre) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaProductoCarta(producto: ProductoCarta) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            producto.imagenUrl?.let { imagen ->
                SubcomposeAsyncImage(
                    model = imagen,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(10.dp)),
                    error = {
                        Box(
                            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Sin foto", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                producto.descripcion?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    String.format(Locale.forLanguageTag("es-PE"), "S/ %.2f", producto.precio),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!producto.disponible) {
                    Text("Agotado", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
