package pe.edu.upeu.solshiranmobile

import androidx.compose.ui.window.ComposeUIViewController
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.context.GlobalContext
import org.koin.dsl.module
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi
import pe.edu.upeu.solshiranmobile.di.initKoin
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

fun MainViewController(apiBaseUrl: String): platform.UIKit.UIViewController {
    if (GlobalContext.getOrNull() == null) {
        initKoin(module {
            single<HttpClientEngine> { Darwin.create() }
            single { ConfiguracionApi(apiBaseUrl) }
            single<AlmacenSesion> { object : AlmacenSesion {
                private var sesion: Sesion? = null
                override suspend fun guardar(sesion: Sesion) { this.sesion = sesion }
                override suspend fun recuperar(): Sesion? = sesion
                override suspend fun borrar() { sesion = null }
            } }
        })
    }
    return ComposeUIViewController { App() }
}
