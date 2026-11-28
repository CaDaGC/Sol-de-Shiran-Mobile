package pe.edu.upeu.solshiranmobile.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.dsl.onClose
import pe.edu.upeu.solshiranmobile.data.remote.*
import pe.edu.upeu.solshiranmobile.data.repository.*
import pe.edu.upeu.solshiranmobile.domain.repository.*
import pe.edu.upeu.solshiranmobile.domain.usecase.*
import pe.edu.upeu.solshiranmobile.presentation.auth.LoginViewModel
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel
import pe.edu.upeu.solshiranmobile.presentation.sesion.SesionViewModel

val dataModule = module {
    single { HttpClientFactory.crear(get()) } onClose { it?.close() }
    single { AuthApiService(get(), get()) }
    single { EstadiaApiService(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<EstadiaRepository> { EstadiaRepositoryImpl(get()) }
}
val domainModule = module {
    factory { IniciarSesionUseCase(get()) }
    factory { RecuperarSesionUseCase(get()) }
    factory { CerrarSesionUseCase(get()) }
    factory { ObservarSesionUseCase(get()) }
    factory { ConsultarEstadiaUseCase(get(), get()) }
}
val presentationModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { SesionViewModel(get(), get(), get()) }
    viewModel { InicioViewModel(get()) }
}
fun initKoin(moduloPlataforma: Module) {
    startKoin { modules(dataModule, domainModule, presentationModule, moduloPlataforma) }
}
