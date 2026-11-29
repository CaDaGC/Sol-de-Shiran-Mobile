package pe.edu.upeu.solshiranmobile.presentation

import androidx.lifecycle.ViewModelStore
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.RestauranteRepository
import pe.edu.upeu.solshiranmobile.domain.usecase.*
import pe.edu.upeu.solshiranmobile.fixtures.*
import pe.edu.upeu.solshiranmobile.presentation.restaurantes.RestaurantesViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantesViewModelTest {
    private val uno = Estadia(4, "RSS00004", 2, "Cabaña Sol", "Cliente")
    private val dos = Estadia(5, "RSS00005", 3, "Cabaña Luna", "Cliente")
    private val local = Restaurante(1, "Restaurante", null, null, null)
    @Test fun exigeElegirCabanaAntesDeSeleccionarYEvitaDobleEnvio() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        var selecciones = 0
        val respuesta = CompletableDeferred<SeleccionRestaurante>()
        val repo = object : RestauranteRepository {
            override suspend fun consultar(sesion: Sesion, idReserva: Long?) = InicioRestaurantes(listOf(uno, dos), listOf(uno, dos).find { it.idReserva == idReserva }, if (idReserva == null) emptyList() else listOf(local))
            override suspend fun seleccionar(sesion: Sesion, idRestaurante: Long, idReserva: Long): SeleccionRestaurante {
                selecciones++
                assertEquals(5L, idReserva)
                return respuesta.await()
            }
        }
        val vm = RestaurantesViewModel(ConsultarRestaurantesUseCase(auth, repo), SeleccionarRestauranteUseCase(auth, repo))
        val almacen = ViewModelStore().apply { put("restaurantes", vm) }
        try {
            vm.cargar(); runCurrent()
            vm.elegir(1); runCurrent(); assertEquals(0, selecciones)
            vm.cargar(5); runCurrent(); assertEquals(dos, vm.estado.value.inicio?.entrega)
            vm.elegir(1); vm.elegir(1); runCurrent(); assertEquals(1, selecciones)
            respuesta.complete(SeleccionRestaurante(dos, local)); runCurrent()
            assertEquals(dos, vm.estado.value.seleccion?.entrega)
            vm.volver(); assertNull(vm.estado.value.seleccion)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
    @Test fun cambioDeCabanaCancelaRespuestaAnterior() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        val anterior = CompletableDeferred<Unit>()
        val repo = object : RestauranteRepository {
            override suspend fun consultar(sesion: Sesion, idReserva: Long?): InicioRestaurantes {
                if (idReserva == 4L) anterior.await()
                val entrega = if (idReserva == 4L) uno else dos
                return InicioRestaurantes(listOf(uno, dos), entrega, listOf(local))
            }
            override suspend fun seleccionar(sesion: Sesion, idRestaurante: Long, idReserva: Long) = SeleccionRestaurante(dos, local)
        }
        val vm = RestaurantesViewModel(ConsultarRestaurantesUseCase(auth, repo), SeleccionarRestauranteUseCase(auth, repo))
        val almacen = ViewModelStore().apply { put("restaurantes", vm) }
        try {
            vm.cargar(4); runCurrent(); vm.cargar(5); runCurrent()
            anterior.complete(Unit); runCurrent()
            assertEquals(dos, vm.estado.value.inicio?.entrega)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
}
