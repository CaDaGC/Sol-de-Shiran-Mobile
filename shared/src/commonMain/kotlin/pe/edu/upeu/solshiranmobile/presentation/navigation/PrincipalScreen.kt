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
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal
import pe.edu.upeu.solshiranmobile.presentation.components.*
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioScreen
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    sesion: Sesion,
    cerrando: Boolean,
    cerrarSesion: () -> Unit,
    pantallaCarta: (@Composable (CartaDigital, () -> Unit) -> Unit)? = null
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
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    val habilitado = estado.estadia?.activa == true && !estado.cargando && estado.error == null
    fun navegar(destino: DestinoPrincipal) {
        nav.navigate(destino.ruta) { popUpTo(nav.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { inicio.verificar() }
    LaunchedEffect(habilitado, ruta) {
        if (!habilitado && actual in listOf(DestinoPrincipal.RESTAURANTES, DestinoPrincipal.CARRITO)) navegar(DestinoPrincipal.INICIO)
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
        topBar = { TopAppBar(title = { Text(when { enCarta -> "Carta digital"; actual == DestinoPrincipal.INICIO -> "Sol de Shirán"; else -> actual.titulo }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (enCarta) IconButton(onClick = { nav.popBackStack() }) { IconoApp(TipoIcono.VOLVER, "Volver a restaurantes") }
                else if (actual != DestinoPrincipal.INICIO) IconButton(onClick = {
                    if (actual == DestinoPrincipal.RESTAURANTES && estadoRestaurantes.seleccion != null) restaurantes.volver()
                    else navegar(DestinoPrincipal.INICIO)
                }) { IconoApp(TipoIcono.VOLVER, "Volver al inicio") }
            },
            actions = { TextButton(onClick = { confirmarSalida = true }, enabled = !cerrando) { Text("Salir") } }) },
        bottomBar = { if (!enCarta) NavigationBar {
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
        NavHost(navController = nav, startDestination = DestinoPrincipal.INICIO.ruta, modifier = Modifier.fillMaxSize().padding(espacio)) {
            composable(DestinoPrincipal.INICIO.ruta) { InicioScreen(sesion, estado, inicio::verificar, { navegar(DestinoPrincipal.RESTAURANTES) }) }
            composable(DestinoPrincipal.RESTAURANTES.ruta) {
                RestaurantesScreen(restaurantes, abrirCarta = pantallaCarta != null)
            }
            if (pantallaCarta != null) {
                composable<CartaDigital> { entradaCarta ->
                    pantallaCarta(entradaCarta.toRoute<CartaDigital>()) { nav.popBackStack() }
                }
            }
            DestinoPrincipal.entries.filter { it != DestinoPrincipal.INICIO && it != DestinoPrincipal.RESTAURANTES }.forEach { destino ->
                composable(destino.ruta) { SeccionPendienteScreen(destino, sesion, { navegar(DestinoPrincipal.INICIO) }, { confirmarSalida = true }) }
            }
        }
    }
    if (confirmarSalida) AlertDialog(onDismissRequest = { confirmarSalida = false }, title = { Text("Cerrar sesión") }, text = { Text("¿Deseas cerrar tu sesión en este dispositivo?") },
        confirmButton = { TextButton(onClick = { confirmarSalida = false; cerrarSesion() }) { Text("Cerrar sesión") } },
        dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } })
}
