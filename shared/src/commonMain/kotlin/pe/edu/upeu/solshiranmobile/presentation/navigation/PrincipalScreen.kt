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
import androidx.navigation.compose.*
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesScreen
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesViewModel
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal
import pe.edu.upeu.solshiranmobile.presentation.components.*
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioScreen
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(sesion: Sesion, cerrando: Boolean, cerrarSesion: () -> Unit) {
    val inicio = koinViewModel<InicioViewModel>(key = "inicio-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estado by inicio.estado.collectAsStateWithLifecycle()
    val restaurantes = koinViewModel<RestaurantesViewModel>(key = "restaurantes-" + sesion.idUsuario + "-" + sesion.expiraEn)
    val estadoRestaurantes by restaurantes.estado.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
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
    Scaffold(
        topBar = { TopAppBar(title = { Text(if (actual == DestinoPrincipal.INICIO) "Sol de Shirán" else actual.titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = { if (actual != DestinoPrincipal.INICIO) IconButton(onClick = { if (actual == DestinoPrincipal.RESTAURANTES && estadoRestaurantes.seleccion != null) restaurantes.volver() else navegar(DestinoPrincipal.INICIO) }) { IconoApp(TipoIcono.VOLVER, "Volver al inicio") } },
            actions = { TextButton(onClick = { confirmarSalida = true }, enabled = !cerrando) { Text("Salir") } }) },
        bottomBar = { NavigationBar {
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
                RestaurantesScreen(restaurantes)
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
