package pe.edu.upeu.solshiranmobile.di

import androidx.lifecycle.ViewModelStore
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import kotlin.test.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.presentation.auth.LoginViewModel
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel
import pe.edu.upeu.solshiranmobile.presentation.sesion.SesionViewModel
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class AppModuleTest {
    @Test fun resuelveLasDependenciasDeLaAplicacion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val plataforma = module {
            single<HttpClientEngine> { MockEngine { respond("{}") } }
            single { ConfiguracionApi("http://pruebas") }
            single<AlmacenSesion> { object : AlmacenSesion {
                override suspend fun guardar(sesion: Sesion) = Unit
                override suspend fun recuperar(): Sesion? = null
                override suspend fun borrar() = Unit
            } }
        }
        val app = koinApplication { modules(dataModule, domainModule, presentationModule, plataforma) }
        val almacen = ViewModelStore()
        try {
            val sesion = app.koin.get<SesionViewModel>(); almacen.put("sesion", sesion)
            almacen.put("login", app.koin.get<LoginViewModel>())
            almacen.put("inicio", app.koin.get<InicioViewModel>())
            almacen.put("historial", app.koin.get<HistorialPedidosViewModel>())
            runCurrent(); assertFalse(sesion.estado.value.comprobando)
        } finally { almacen.clear(); app.close(); Dispatchers.resetMain() }
    }
}
