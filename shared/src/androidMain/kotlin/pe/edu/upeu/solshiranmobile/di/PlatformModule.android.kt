package pe.edu.upeu.solshiranmobile.di

import android.content.Context
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesionAndroid
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi
import pe.edu.upeu.solshiranmobile.data.repository.CartaDigitalRepository
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital
import pe.edu.upeu.solshiranmobile.presentation.carta.CartaDigitalViewModel

fun platformModuleAndroid(context: Context, urlBase: String) = module {
    single<HttpClientEngine> { OkHttp.create() }
    single<AlmacenSesion> { AlmacenSesionAndroid(context.applicationContext) }
    single { ConfiguracionApi(urlBase) }
    single { CartaDigitalRepository(get(), get()) }
    viewModel { (ruta: CartaDigital) -> CartaDigitalViewModel(ruta, get(), get()) }
}
