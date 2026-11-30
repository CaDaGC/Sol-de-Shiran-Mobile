package pe.edu.upeu.solshiranmobile.presentation.carta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import java.util.Locale
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.presentation.carrito.AccionesCarritoCarta
import pe.edu.upeu.solshiranmobile.presentation.carrito.ResultadoAgregar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartaDigitalScreen(ruta: CartaDigital, onVolver: () -> Unit, carrito: AccionesCarritoCarta) {
    val viewModel = koinViewModel<CartaDigitalViewModel>(parameters = { parametersOf(ruta) })
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.actualizarCarta() }
    val avisos = remember { SnackbarHostState() }
    val ambito = rememberCoroutineScope()
    var productoPendiente by remember { mutableStateOf<ProductoCarta?>(null) }

    fun agregar(producto: ProductoCarta, reemplazar: Boolean = false) {
        val mensaje = when (carrito.agregar(producto, reemplazar)) {
            ResultadoAgregar.AGREGADO -> "${producto.nombre} agregado al carrito."
            ResultadoAgregar.OTRA_ENTREGA -> {
                productoPendiente = producto
                return
            }
            ResultadoAgregar.ENVIO_PENDIENTE -> "Revisa el envío pendiente en tu carrito."
            ResultadoAgregar.LIMITE -> "El carrito alcanzó el límite de productos o importe."
            ResultadoAgregar.NO_DISPONIBLE -> "Este producto no se puede agregar al carrito."
        }
        ambito.launch {
            avisos.currentSnackbarData?.dismiss()
            avisos.showSnackbar(mensaje)
        }
    }

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = estado.cargando,
            onRefresh = viewModel::actualizarCarta,
            modifier = Modifier.fillMaxSize(),
        ) {
            ContenidoCarta(ruta, estado, carrito.puedeAgregar, viewModel::filtrar, viewModel::reintentar, onVolver) {
                agregar(it)
            }
        }
        SnackbarHost(avisos, Modifier.align(Alignment.BottomCenter))
    }
    productoPendiente?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoPendiente = null },
            title = { Text("¿Reemplazar carrito?") },
            text = { Text("Tu carrito tiene productos de otro restaurante o reserva. Si continúas, se quitarán esos productos.") },
            confirmButton = {
                Button(onClick = {
                    productoPendiente = null
                    agregar(producto, reemplazar = true)
                }) { Text("Reemplazar") }
            },
            dismissButton = { OutlinedButton(onClick = { productoPendiente = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ContenidoCarta(
    ruta: CartaDigital,
    estado: CartaDigitalUiState,
    puedeAgregar: Boolean,
    filtrar: (Long?) -> Unit,
    reintentar: () -> Unit,
    onVolver: () -> Unit,
    onAgregar: (ProductoCarta) -> Unit
) {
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
                style = MaterialTheme.typography.headlineLarge
            )
            HorizontalDivider(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            )
        }
        if (estado.categorias.isNotEmpty()) {
            item { FiltrosCarta(estado, filtrar) }
        }
        when {
            estado.cargando -> Unit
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
                            OutlinedButton(onClick = reintentar) { Text("Reintentar") }
                        }
                    }
                }
            }
            estado.productos.isEmpty() -> item {
                Text(
                    if (estado.idCategoria == null) {
                        "Este restaurante aún no tiene productos en su carta."
                    } else {
                        "No hay productos en esta categoría."
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            else -> items(estado.productos, key = { it.id }) { producto ->
                TarjetaProductoCarta(producto, puedeAgregar) { onAgregar(producto) }
            }
        }
    }
}

@Composable
private fun FiltrosCarta(estado: CartaDigitalUiState, filtrar: (Long?) -> Unit) {
    val paleta = MaterialTheme.colorScheme
    val colores = FilterChipDefaults.filterChipColors(
        labelColor = paleta.onSurface,
        selectedContainerColor = paleta.secondaryContainer,
        selectedLabelColor = paleta.onSurface,
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = estado.idCategoria == null,
                onClick = { filtrar(null) },
                label = { Text("Todas las categorías") },
                colors = colores,
            )
        }
        items(estado.categorias, key = { it.id }) { categoria ->
            FilterChip(
                selected = estado.idCategoria == categoria.id,
                onClick = { filtrar(categoria.id) },
                label = { Text(categoria.nombre) },
                colors = colores,
            )
        }
    }
}

@Composable
private fun TarjetaProductoCarta(producto: ProductoCarta, puedeAgregar: Boolean, onAgregar: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            producto.imagenUrl?.let { imagen ->
                SubcomposeAsyncImage(
                    model = imagen,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(92.dp).clip(MaterialTheme.shapes.small),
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
                Text(producto.nombre, style = MaterialTheme.typography.titleLarge)
                producto.descripcion?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    String.format(Locale.forLanguageTag("es-PE"), "S/ %.2f", producto.precio),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
                if (!producto.disponible) {
                    Text("Agotado", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                } else {
                    FilledTonalButton(
                        onClick = onAgregar,
                        enabled = puedeAgregar,
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    ) { Text("Agregar al carrito") }
                }
            }
        }
        HorizontalDivider(
            Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.40f),
        )
    }
}
