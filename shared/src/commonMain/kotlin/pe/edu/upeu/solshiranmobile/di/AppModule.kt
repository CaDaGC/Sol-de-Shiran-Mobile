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
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoViewModel
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosViewModel
import pe.edu.upeu.solshiranmobile.presentation.perfil.PerfilViewModel
import pe.edu.upeu.solshiranmobile.presentation.inicio.InicioViewModel
import pe.edu.upeu.solshiranmobile.presentation.sesion.SesionViewModel

import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesViewModel

val dataModule = module {
    single { HttpClientFactory.crear(get()) } onClose { it?.close() }
    single { AuthApiService(get(), get()) }
    single { EstadiaApiService(get(), get()) }
    single { RestauranteApiService(get(), get()) }
    single { PedidoApiService(get(), get()) }
    single { PerfilApiService(get(), get()) }
    single<PedidoRepository> { PedidoRepositoryImpl(get()) }
    single<HistorialPedidosRepository> { HistorialPedidosRepositoryImpl(get()) }
    single<PerfilRepository> { PerfilRepositoryImpl(get()) }
    single<RestauranteRepository> { RestauranteRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<EstadiaRepository> { EstadiaRepositoryImpl(get()) }
}
val domainModule = module {
    factory { IniciarSesionUseCase(get()) }
    factory { RecuperarSesionUseCase(get()) }
    factory { CerrarSesionUseCase(get()) }
    factory { ObservarSesionUseCase(get()) }
    factory { ConsultarEstadiaUseCase(get(), get()) }
    factory { ConsultarRestaurantesUseCase(get(), get()) }
    factory { SeleccionarRestauranteUseCase(get(), get()) }
    factory { EnviarPedidoUseCase(get(), get()) }
    factory { ConsultarHistorialPedidosUseCase(get(), get()) }
    factory { GestionarPerfilUseCase(get(), get()) }
}
val presentationModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { SesionViewModel(get(), get(), get()) }
    viewModel { InicioViewModel(get()) }
    viewModel { RestaurantesViewModel(get(), get()) }
    viewModel { CarritoViewModel(get(), get()) }
    viewModel { HistorialPedidosViewModel(get()) }
    viewModel { PerfilViewModel(get()) }
}
fun initKoin(moduloPlataforma: Module) {
    startKoin { modules(dataModule, domainModule, presentationModule, moduloPlataforma) }
}
