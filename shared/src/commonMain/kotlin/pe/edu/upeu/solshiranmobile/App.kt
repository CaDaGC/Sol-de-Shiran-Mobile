package pe.edu.upeu.solshiranmobile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.presentation.auth.LoginScreen
import pe.edu.upeu.solshiranmobile.presentation.auth.LoginViewModel
import pe.edu.upeu.solshiranmobile.presentation.carrito.AccionesCarritoCarta
import pe.edu.upeu.solshiranmobile.presentation.navigation.PrincipalScreen
import pe.edu.upeu.solshiranmobile.presentation.sesion.SesionViewModel
import pe.edu.upeu.solshiranmobile.presentation.theme.TemaSolShiran

@Composable
fun App(
    pantallaCarta: (@Composable (CartaDigital, () -> Unit, AccionesCarritoCarta) -> Unit)? = null,
    webPublica: String? = null,
) {
    val sesionVm = koinViewModel<SesionViewModel>()
    val navegador = LocalUriHandler.current
    val estado by sesionVm.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { sesionVm.validarVigencia() }
    TemaSolShiran {
        Surface(Modifier.fillMaxSize()) {
            if (estado.comprobando) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else {
                val sesion = estado.sesion
                if (sesion == null) {
                    val loginVm = koinViewModel<LoginViewModel>()
                    val login by loginVm.estado.collectAsStateWithLifecycle()
                    LoginScreen(
                        login, estado.mensaje, loginVm::cambiarCorreo, loginVm::cambiarContrasena,
                        loginVm::alternarContrasena, loginVm::ingresar,
                        crearCuenta = webPublica?.let { origen -> { navegador.openUri("$origen/registro") } },
                    )
                } else key(sesion.idUsuario, sesion.expiraEn) {
                    PrincipalScreen(
                        sesion, estado.cerrando, sesionVm::cerrarSesion, pantallaCarta,
                        irReservasWeb = webPublica?.let { origen -> { navegador.openUri("$origen/mis-reservas") } },
                        irCatalogoWeb = webPublica?.let { origen -> { navegador.openUri("$origen/catalogo") } },
                    )
                }
            }
        }
    }
}
