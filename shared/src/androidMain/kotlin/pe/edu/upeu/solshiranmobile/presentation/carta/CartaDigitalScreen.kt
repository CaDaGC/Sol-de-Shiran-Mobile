package pe.edu.upeu.solshiranmobile.presentation.carta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import java.util.Locale
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.domain.model.TipoCarta
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.presentation.carrito.AccionesCarritoCarta
import pe.edu.upeu.solshiranmobile.presentation.carrito.ResultadoAgregar
import pe.edu.upeu.solshiranmobile.presentation.components.IconoApp
import pe.edu.upeu.solshiranmobile.presentation.components.TipoIcono

@Composable
fun CartaDigitalScreen(ruta: CartaDigital, onVolver: () -> Unit, carrito: AccionesCarritoCarta) {
    val viewModel = koinViewModel<CartaDigitalViewModel>(parameters = { parametersOf(ruta) })
    val estado by viewModel.estado.collectAsStateWithLifecycle()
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

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            ContenidoCarta(ruta, estado, carrito.puedeAgregar, viewModel::filtrar, viewModel::reintentar, onVolver) {
                agregar(it)
            }
            SnackbarHost(avisos, Modifier.align(Alignment.BottomCenter))
        }
        Surface(tonalElevation = 2.dp) {
            Button(
                onClick = carrito.abrir,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                IconoApp(TipoIcono.CARRITO)
                Spacer(Modifier.width(8.dp))
                Text(if (carrito.cantidad > 0) "Ver carrito (${carrito.cantidad})" else "Ver carrito")
            }
        }
    }
    productoPendiente?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoPendiente = null },
            title = { Text("¿Reemplazar carrito?") },
            text = { Text("Tu carrito tiene productos de otro restaurante o reserva. Si continúas, se quitarán esos productos.") },
            confirmButton = {
                TextButton(onClick = {
                    productoPendiente = null
                    agregar(producto, reemplazar = true)
                }) { Text("Reemplazar") }
            },
            dismissButton = { TextButton(onClick = { productoPendiente = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ContenidoCarta(
    ruta: CartaDigital,
    estado: CartaDigitalUiState,
    puedeAgregar: Boolean,
    filtrar: (Long?, TipoCarta?) -> Unit,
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
                style = MaterialTheme.typography.headlineSmall
            )
        }
        if (estado.categorias.isNotEmpty()) {
            item { FiltrosCarta(estado, filtrar) }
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
                            OutlinedButton(onClick = reintentar) { Text("Reintentar") }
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
                TarjetaProductoCarta(producto, puedeAgregar) { onAgregar(producto) }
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
private fun TarjetaProductoCarta(producto: ProductoCarta, puedeAgregar: Boolean, onAgregar: () -> Unit) {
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
                } else {
                    TextButton(onClick = onAgregar, enabled = puedeAgregar) { Text("Agregar al carrito") }
                }
            }
        }
    }
}
