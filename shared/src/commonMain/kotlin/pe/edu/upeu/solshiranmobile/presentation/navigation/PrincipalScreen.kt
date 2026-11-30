package pe.edu.upeu.solshiranmobile.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesScreen
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesViewModel
import pe.edu.upeu.solshiranmobile.domain.model.EntregaPedido
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal
import pe.edu.upeu.solshiranmobile.presentation.carrito.AccionesCarritoCarta
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoScreen
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoViewModel
import pe.edu.upeu.solshiranmobile.presentation.carrito.ResultadoAgregar
import pe.edu.upeu.solshiranmobile.presentation.components.*
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioScreen
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosScreen
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosViewModel
import pe.edu.upeu.solshiranmobile.presentation.perfil.PerfilScreen
import pe.edu.upeu.solshiranmobile.presentation.perfil.PerfilViewModel

private const val RUTA_PRINCIPAL = "principal"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    sesion: Sesion,
    cerrando: Boolean,
    cerrarSesion: () -> Unit,
    pantallaCarta: (@Composable (CartaDigital, () -> Unit, AccionesCarritoCarta) -> Unit)? = null
) {
    val inicio = koinViewModel<InicioViewModel>(key = "inicio-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estado by inicio.estado.collectAsStateWithLifecycle()
    val restaurantes = koinViewModel<RestaurantesViewModel>(key = "restaurantes-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estadoRestaurantes by restaurantes.estado.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val enCarta = entrada?.destination?.hasRoute<CartaDigital>() == true
    val ruta = entrada?.destination?.route ?: DestinoPrincipal.INICIO.ruta
    val actual = DestinoPrincipal.entries.firstOrNull { it.ruta == ruta } ?: DestinoPrincipal.INICIO
    val enCarrito = pantallaCarta != null && actual == DestinoPrincipal.CARRITO
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    val habilitado = estado.estadia?.activa == true && !estado.cargando && estado.error == null
    val puedePedir by rememberUpdatedState(habilitado)
    fun navegar(destino: DestinoPrincipal) {
        nav.navigate(destino.ruta) { popUpTo(nav.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true }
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
    Scaffold(
        topBar = { TopAppBar(title = { Text(when { enCarta -> "Carta digital"; enCarrito -> "Carrito de pedido"; actual == DestinoPrincipal.INICIO -> "Sol de Shirán"; else -> actual.titulo }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (enCarta) IconButton(onClick = { nav.popBackStack() }) { IconoApp(TipoIcono.VOLVER, "Volver a restaurantes") }
                else if (enCarrito) IconButton(onClick = {
                    if (!nav.popBackStack()) navegar(DestinoPrincipal.INICIO)
                }) { IconoApp(TipoIcono.VOLVER, "Volver") }
                else if (actual != DestinoPrincipal.INICIO) IconButton(onClick = {
                    if (actual == DestinoPrincipal.RESTAURANTES && estadoRestaurantes.seleccion != null) restaurantes.volver()
                    else navegar(DestinoPrincipal.INICIO)
                }) { IconoApp(TipoIcono.VOLVER, "Volver al inicio") }
            },
            actions = {
                if (actual == DestinoPrincipal.INICIO) TextButton(onClick = { navegar(DestinoPrincipal.PEDIDOS) }) { Text("Mis pedidos") }
                TextButton(onClick = { confirmarSalida = true }, enabled = !cerrando) { Text("Salir") }
            }) },
        bottomBar = { if (!enCarta && !enCarrito) NavigationBar {
            DestinoPrincipal.entries.forEach { destino ->
                val requiereEstadia = destino == DestinoPrincipal.RESTAURANTES || destino == DestinoPrincipal.CARRITO
                NavigationBarItem(selected = actual == destino, onClick = { navegar(destino) }, enabled = !requiereEstadia || habilitado,
                    icon = { IconoApp(when (destino) {
                        DestinoPrincipal.INICIO -> TipoIcono.INICIO
                        DestinoPrincipal.RESTAURANTES -> TipoIcono.RESTAURANTES
                        DestinoPrincipal.CARRITO -> TipoIcono.CARRITO
                        DestinoPrincipal.PEDIDOS -> TipoIcono.PEDIDOS
                        DestinoPrincipal.PERFIL -> TipoIcono.PERFIL
                    }) }, label = { Text(destino.titulo, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2) }, alwaysShowLabel = true)
            }
        } },
    ) { espacio ->
        NavHost(
            navController = nav,
            startDestination = DestinoPrincipal.INICIO.ruta,
            route = RUTA_PRINCIPAL,
            modifier = Modifier.fillMaxSize().padding(espacio)
        ) {
            composable(DestinoPrincipal.INICIO.ruta) { InicioScreen(sesion, estado, inicio::verificar, { navegar(DestinoPrincipal.RESTAURANTES) }) }
            composable(DestinoPrincipal.PEDIDOS.ruta) {
                val pedidos = koinViewModel<HistorialPedidosViewModel>(key = "pedidos-${sesion.idUsuario}-${sesion.expiraEn}")
                HistorialPedidosScreen(pedidos)
            }
            composable(DestinoPrincipal.PERFIL.ruta) {
                val perfil = koinViewModel<PerfilViewModel>(key = "perfil-${sesion.idUsuario}-${sesion.expiraEn}")
                PerfilScreen(perfil)
            }
            composable(DestinoPrincipal.RESTAURANTES.ruta) {
                RestaurantesScreen(restaurantes, abrirCarta = pantallaCarta != null)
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
                        cantidad = estadoCarrito.carrito?.cantidad ?: 0,
                        puedeAgregar = puedePedir && entrega != null && estadoCarrito.puedeEditar,
                        agregar = { producto, reemplazar ->
                            if (entrega != null && puedePedir) carrito.agregar(entrega, producto, reemplazar)
                            else ResultadoAgregar.NO_DISPONIBLE
                        },
                        abrir = { nav.navigate(DestinoPrincipal.CARRITO.ruta) { launchSingleTop = true } }
                    ))
                }
                composable(DestinoPrincipal.CARRITO.ruta) { entradaCarrito ->
                    val padre = remember(entradaCarrito) { nav.getBackStackEntry(RUTA_PRINCIPAL) }
                    val carrito = koinViewModel<CarritoViewModel>(viewModelStoreOwner = padre)
                    val estadoCarrito by carrito.estado.collectAsStateWithLifecycle()
                    val idReserva = estadoCarrito.carrito?.entrega?.idReserva
                    val entregaVigente = puedePedir && estado.estadia?.estadias?.any { it.idReserva == idReserva } == true
                    CarritoScreen(
                        estado = estadoCarrito,
                        entregaVigente = entregaVigente,
                        verificandoEstadia = estado.cargando,
                        cambiarCantidad = carrito::cambiarCantidad,
                        cambiarObservaciones = carrito::cambiarObservaciones,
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
                composable(destino.ruta) { SeccionPendienteScreen(destino, sesion, { navegar(DestinoPrincipal.INICIO) }, { confirmarSalida = true }) }
            }
        }
    }
    if (confirmarSalida) AlertDialog(onDismissRequest = { confirmarSalida = false }, title = { Text("Cerrar sesión") }, text = { Text("¿Deseas cerrar tu sesión en este dispositivo?") },
        confirmButton = { TextButton(onClick = { confirmarSalida = false; cerrarSesion() }) { Text("Cerrar sesión") } },
        dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } })
}
