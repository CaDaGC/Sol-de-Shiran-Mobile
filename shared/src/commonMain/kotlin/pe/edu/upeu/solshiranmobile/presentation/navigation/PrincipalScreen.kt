package pe.edu.upeu.solshiranmobile.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesScreen
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesViewModel
import pe.edu.upeu.solshiranmobile.domain.model.EntregaPedido
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.getPlatform
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal
import pe.edu.upeu.solshiranmobile.presentation.carrito.AccionesCarritoCarta
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoScreen
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoViewModel
import pe.edu.upeu.solshiranmobile.presentation.carrito.ResultadoAgregar
import pe.edu.upeu.solshiranmobile.presentation.components.*
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioScreen
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel
import pe.edu.upeu.solshiranmobile.presentation.pedidos.DetallePedidoScreen
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosScreen
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosViewModel
import pe.edu.upeu.solshiranmobile.presentation.perfil.PerfilScreen
import pe.edu.upeu.solshiranmobile.presentation.perfil.PerfilViewModel

private const val RUTA_PRINCIPAL = "principal"

@Serializable
private data class RutaDetallePedido(val idPedido: Long)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    sesion: Sesion,
    cerrando: Boolean,
    cerrarSesion: () -> Unit,
    pantallaCarta: (@Composable (CartaDigital, () -> Unit, AccionesCarritoCarta) -> Unit)? = null,
    irReservasWeb: (() -> Unit)? = null,
    irCatalogoWeb: (() -> Unit)? = null,
) {
    val esIos = getPlatform().name.startsWith("iOS", ignoreCase = true)
    val inicio = koinViewModel<InicioViewModel>(key = "inicio-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estado by inicio.estado.collectAsStateWithLifecycle()
    val restaurantes = koinViewModel<RestaurantesViewModel>(key = "restaurantes-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estadoRestaurantes by restaurantes.estado.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val enCarta = entrada?.destination?.hasRoute<CartaDigital>() == true
    val enDetallePedido = entrada?.destination?.hasRoute<RutaDetallePedido>() == true
    val ruta = entrada?.destination?.route ?: DestinoPrincipal.INICIO.ruta
    val actual = if (enCarta) DestinoPrincipal.RESTAURANTES
    else DestinoPrincipal.entries.firstOrNull { it.ruta == ruta } ?: DestinoPrincipal.INICIO
    val enCarrito = pantallaCarta != null && actual == DestinoPrincipal.CARRITO
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    val habilitado = estado.estadia?.activa == true && !estado.cargando && estado.error == null
    val puedePedir by rememberUpdatedState(habilitado)
    fun navegar(destino: DestinoPrincipal) {
        nav.navigate(destino.ruta) { popUpTo(nav.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true }
    }
    fun abrirCarritoDesdeCarta() {
        nav.navigate(DestinoPrincipal.CARRITO.ruta) { launchSingleTop = true }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { inicio.verificar() }
    LaunchedEffect(habilitado, ruta, estado.cargando) {
        val requiereEstadia = enCarta || actual == DestinoPrincipal.RESTAURANTES ||
            (actual == DestinoPrincipal.CARRITO && !enCarrito)
        if (!habilitado && !estado.cargando && requiereEstadia) {
            navegar(DestinoPrincipal.INICIO)
        }
    }
    val seleccion = estadoRestaurantes.seleccion
    LaunchedEffect(pantallaCarta, seleccion, ruta, habilitado) {
        if (pantallaCarta != null && seleccion != null && ruta == DestinoPrincipal.RESTAURANTES.ruta && habilitado) {
            nav.navigate(CartaDigital(
                idRestaurante = seleccion.restaurante.idRestaurante,
                idReserva = seleccion.entrega.idReserva,
                nombreRestaurante = seleccion.restaurante.nombre
            )) { launchSingleTop = true }
            restaurantes.volver()
        }
    }
    val tituloBarra: @Composable () -> Unit = {
        Text(
            when {
                enCarta -> "Carta digital"
                enCarrito -> "Carrito de pedido"
                enDetallePedido -> "Detalle del pedido"
                ruta == DestinoPrincipal.INICIO.ruta -> "Sol de Shirán"
                else -> actual.titulo
            },
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    val iconoNavegacion: @Composable () -> Unit = {
        if (enCarta) IconButton(onClick = { nav.popBackStack() }) { IconoApp(TipoIcono.VOLVER, "Volver a restaurantes") }
        else if (enDetallePedido) IconButton(onClick = { nav.popBackStack() }) {
            IconoApp(TipoIcono.VOLVER, "Volver a mis pedidos")
        }
        else if (enCarrito) IconButton(onClick = {
            if (!nav.popBackStack()) navegar(DestinoPrincipal.INICIO)
        }) { IconoApp(TipoIcono.VOLVER, "Volver") }
        else if (actual == DestinoPrincipal.PEDIDOS &&
            nav.previousBackStackEntry?.destination?.route == DestinoPrincipal.CARRITO.ruta
        ) IconButton(onClick = { nav.popBackStack() }) {
            IconoApp(TipoIcono.VOLVER, "Volver al carrito")
        }
        else if (actual != DestinoPrincipal.INICIO) IconButton(onClick = {
            if (actual == DestinoPrincipal.RESTAURANTES && estadoRestaurantes.seleccion != null) restaurantes.volver()
            else navegar(DestinoPrincipal.INICIO)
        }) { IconoApp(TipoIcono.VOLVER, "Volver al inicio") }
    }
    val accionesBarra: @Composable RowScope.() -> Unit = {
        if (enCarta) {
            val padre = remember(entrada) { nav.getBackStackEntry(RUTA_PRINCIPAL) }
            val carrito = koinViewModel<CarritoViewModel>(viewModelStoreOwner = padre)
            val estadoCarrito by carrito.estado.collectAsStateWithLifecycle()
            val cantidad = estadoCarrito.carrito?.cantidad ?: 0L
            FilledTonalIconButton(
                onClick = ::abrirCarritoDesdeCarta,
                modifier = Modifier.padding(end = 8.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                BadgedBox(badge = {
                    if (cantidad > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) { Text(if (cantidad > 99) "99+" else cantidad.toString()) }
                    }
                }) {
                    val descripcion = if (cantidad > 0) "Ver carrito, $cantidad en total" else "Ver carrito"
                    IconoApp(TipoIcono.CARRITO, descripcion)
                }
            }
        } else if (ruta == DestinoPrincipal.INICIO.ruta) {
            TextButton(onClick = { navegar(DestinoPrincipal.PEDIDOS) }) { Text("Mis pedidos") }
        }
    }
    val coloresBarra = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
    )
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (esIos) {
                CenterAlignedTopAppBar(
                    title = tituloBarra,
                    navigationIcon = iconoNavegacion,
                    actions = accionesBarra,
                    colors = coloresBarra,
                )
            } else {
                TopAppBar(
                    title = tituloBarra,
                    navigationIcon = iconoNavegacion,
                    actions = accionesBarra,
                    colors = coloresBarra,
                )
            }
        },
        bottomBar = {
            if (!enCarrito && !enDetallePedido) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    NavigationBar(
                        containerColor = if (esIos) MaterialTheme.colorScheme.background
                        else MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        DestinoPrincipal.entries.forEach { destino ->
                            val requiereEstadia = destino == DestinoPrincipal.RESTAURANTES || destino == DestinoPrincipal.CARRITO
                            NavigationBarItem(
                                selected = actual == destino,
                                onClick = {
                                    when {
                                        enCarta && destino == DestinoPrincipal.CARRITO -> abrirCarritoDesdeCarta()
                                        enCarta && destino == DestinoPrincipal.RESTAURANTES -> nav.popBackStack()
                                        else -> navegar(destino)
                                    }
                                },
                                enabled = !requiereEstadia || habilitado,
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = if (esIos) MaterialTheme.colorScheme.background
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = if (esIos) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                icon = {
                                    IconoApp(when (destino) {
                                        DestinoPrincipal.INICIO -> TipoIcono.INICIO
                                        DestinoPrincipal.RESTAURANTES -> TipoIcono.RESTAURANTES
                                        DestinoPrincipal.CARRITO -> TipoIcono.CARRITO
                                        DestinoPrincipal.PEDIDOS -> TipoIcono.PEDIDOS
                                        DestinoPrincipal.PERFIL -> TipoIcono.PERFIL
                                    })
                                },
                                label = { Text(destino.titulo, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2) },
                                alwaysShowLabel = true,
                            )
                        }
                    }
                }
            }
        },
    ) { espacio ->
        NavHost(
            navController = nav,
            startDestination = DestinoPrincipal.INICIO.ruta,
            route = RUTA_PRINCIPAL,
            modifier = Modifier.fillMaxSize().padding(espacio)
        ) {
            composable(DestinoPrincipal.INICIO.ruta) {
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { inicio.verificar() }
                InicioScreen(
                    sesion, estado, inicio::verificar, irReservasWeb, irCatalogoWeb,
                    irRestaurantes = { navegar(DestinoPrincipal.RESTAURANTES) },
                )
            }
            composable(DestinoPrincipal.PEDIDOS.ruta) {
                val pedidos = koinViewModel<HistorialPedidosViewModel>(key = "pedidos-${sesion.idUsuario}-${sesion.expiraEn}")
                HistorialPedidosScreen(pedidos) { idPedido ->
                    nav.navigate(RutaDetallePedido(idPedido)) { launchSingleTop = true }
                }
            }
            composable<RutaDetallePedido> { entradaDetalle ->
                val detalle = koinViewModel<HistorialPedidosViewModel>()
                DetallePedidoScreen(
                    detalle,
                    entradaDetalle.toRoute<RutaDetallePedido>().idPedido,
                )
            }
            composable(DestinoPrincipal.PERFIL.ruta) {
                val perfil = koinViewModel<PerfilViewModel>(key = "perfil-${sesion.idUsuario}-${sesion.expiraEn}")
                PerfilScreen(perfil, cerrando = cerrando, cerrarSesion = { confirmarSalida = true })
            }
            composable(DestinoPrincipal.RESTAURANTES.ruta) {
                RestaurantesScreen(
                    restaurantes,
                    abrirCarta = pantallaCarta != null,
                    abrirCatalogo = irCatalogoWeb.takeIf { esIos },
                )
            }
            if (pantallaCarta != null) {
                composable<CartaDigital> { entradaCarta ->
                    val padre = remember(entradaCarta) { nav.getBackStackEntry(RUTA_PRINCIPAL) }
                    val carrito = koinViewModel<CarritoViewModel>(viewModelStoreOwner = padre)
                    val estadoCarrito by carrito.estado.collectAsStateWithLifecycle()
                    val carta = entradaCarta.toRoute<CartaDigital>()
                    val estadia = estado.estadia?.estadias?.firstOrNull { it.idReserva == carta.idReserva }
                    val entrega = estadia?.let {
                        EntregaPedido(carta.idRestaurante, carta.nombreRestaurante, it.idReserva, it.nombreCabana)
                    }
                    pantallaCarta(carta, { nav.popBackStack() }, AccionesCarritoCarta(
                        puedeAgregar = puedePedir && entrega != null && estadoCarrito.puedeEditar,
                        agregar = { producto, reemplazar ->
                            if (entrega != null && puedePedir) carrito.agregar(entrega, producto, reemplazar)
                            else ResultadoAgregar.NO_DISPONIBLE
                        },
                    ))
                }
                composable(DestinoPrincipal.CARRITO.ruta) { entradaCarrito ->
                    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { inicio.verificar() }
                    val padre = remember(entradaCarrito) { nav.getBackStackEntry(RUTA_PRINCIPAL) }
                    val carrito = koinViewModel<CarritoViewModel>(viewModelStoreOwner = padre)
                    val estadoCarrito by carrito.estado.collectAsStateWithLifecycle()
                    val idReserva = estadoCarrito.carrito?.entrega?.idReserva
                    val entregaVigente = puedePedir && estado.estadia?.estadias?.any { it.idReserva == idReserva } == true
                    val reservaNoVigente = idReserva != null && !estado.cargando && estado.error == null &&
                        estado.estadia?.estadias?.none { it.idReserva == idReserva } == true
                    CarritoScreen(
                        estado = estadoCarrito,
                        reservaNoVigente = reservaNoVigente,
                        descartarPendiente = { carrito.descartarPendiente(reservaNoVigente) },
                        verPedidos = { nav.navigate(DestinoPrincipal.PEDIDOS.ruta) { launchSingleTop = true } },
                        cerrarConfirmacion = carrito::cerrarConfirmacion,
                        puedeIrARestaurantes = puedePedir,
                        entregaVigente = entregaVigente,
                        verificandoEstadia = estado.cargando,
                        verificarEstadia = inicio::verificar,
                        cambiarCantidad = carrito::cambiarCantidad,
                        cambiarIndicaciones = carrito::cambiarIndicaciones,
                        elegirPago = carrito::elegirPago,
                        enviar = { carrito.enviar(entregaVigente) },
                        irARestaurantes = {
                            carrito.cerrarConfirmacion()
                            if (!puedePedir) navegar(DestinoPrincipal.INICIO)
                            else if (!nav.popBackStack(DestinoPrincipal.RESTAURANTES.ruta, inclusive = false)) {
                                navegar(DestinoPrincipal.RESTAURANTES)
                            }
                        }
                    )
                }
            }
            DestinoPrincipal.entries.filter {
                it != DestinoPrincipal.INICIO && it != DestinoPrincipal.RESTAURANTES && it != DestinoPrincipal.PEDIDOS &&
                    it != DestinoPrincipal.PERFIL &&
                    (it != DestinoPrincipal.CARRITO || pantallaCarta == null)
            }.forEach { destino ->
                composable(destino.ruta) {
                    if (destino == DestinoPrincipal.CARRITO && esIos && irCatalogoWeb != null) {
                        PantallaCarritoWeb(irCatalogoWeb)
                    } else {
                        SeccionPendienteScreen(destino, sesion, { navegar(DestinoPrincipal.INICIO) }, { confirmarSalida = true })
                    }
                }
            }
        }
    }
    if (confirmarSalida) AlertDialog(onDismissRequest = { confirmarSalida = false }, title = { Text("Cerrar sesión") }, text = { Text("¿Deseas cerrar tu sesión en este dispositivo?") },
        confirmButton = {
            Button(
                onClick = { confirmarSalida = false; cerrarSesion() },
                enabled = !cerrando,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) { Text("Cerrar sesión") }
        },
        dismissButton = { OutlinedButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } })
}

@Composable
private fun PantallaCarritoWeb(abrirCatalogo: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Tu pedido", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Abre el catálogo para elegir restaurante, agregar productos y completar tu pedido.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = abrirCatalogo, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
            Text("Abrir carta y carrito")
        }
    }
}
