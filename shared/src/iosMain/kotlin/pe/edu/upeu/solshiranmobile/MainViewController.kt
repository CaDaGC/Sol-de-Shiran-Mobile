package pe.edu.upeu.solshiranmobile

import androidx.compose.ui.window.ComposeUIViewController
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi
import pe.edu.upeu.solshiranmobile.di.initKoin
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

private const val API_ORIGEN = "https://d1rp42v9fk2b1x.cloudfront.net"

fun initKoinIos() {
    initKoin(module {
        single<HttpClientEngine> { Darwin.create() }
        single { ConfiguracionApi(API_ORIGEN) }
        single<AlmacenSesion> { object : AlmacenSesion {
            private var sesion: Sesion? = null
            override suspend fun guardar(sesion: Sesion) { this.sesion = sesion }
            override suspend fun recuperar(): Sesion? = sesion
            override suspend fun borrar() { sesion = null }
        } }
    })
}

fun MainViewController(): platform.UIKit.UIViewController =
    ComposeUIViewController { App(webPublica = API_ORIGEN) }
