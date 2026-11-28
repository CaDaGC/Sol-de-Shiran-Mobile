package pe.edu.upeu.solshiranmobile.di

import android.content.Context
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesionAndroid
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi

fun platformModuleAndroid(context: Context, urlBase: String) = module {
    single<HttpClientEngine> { OkHttp.create() }
    single<AlmacenSesion> { AlmacenSesionAndroid(context.applicationContext) }
    single { ConfiguracionApi(urlBase) }
}
