package pe.edu.upeu.solshiranmobile.presentation

import androidx.lifecycle.ViewModelStore
import kotlin.test.*
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import pe.edu.upeu.solshiranmobile.domain.usecase.*
import pe.edu.upeu.solshiranmobile.fixtures.*
import pe.edu.upeu.solshiranmobile.presentation.sesion.SesionViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {
    @Test fun cerrarSesionVoluntariamenteNoMuestraAvisoDeExpiracion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo = FakeAuthRepository().apply { guardada = sesionPrueba() }
        val vm = SesionViewModel(ObservarSesionUseCase(repo), RecuperarSesionUseCase(repo), CerrarSesionUseCase(repo))
        val almacen = ViewModelStore().apply { put("sesion", vm) }
        try {
            runCurrent(); assertNotNull(vm.estado.value.sesion)
            vm.cerrarSesion(); runCurrent()
            assertNull(vm.estado.value.sesion); assertNull(vm.estado.value.mensaje)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
    @Test fun vencimientoObligaANuevoLoginConAviso() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo = FakeAuthRepository().apply { guardada = sesionPrueba(expiraEn = Clock.System.now().epochSeconds + 2) }
        val vm = SesionViewModel(ObservarSesionUseCase(repo), RecuperarSesionUseCase(repo), CerrarSesionUseCase(repo))
        val almacen = ViewModelStore().apply { put("sesion", vm) }
        try {
            runCurrent(); advanceTimeBy(3000); runCurrent()
            assertNull(vm.estado.value.sesion); assertTrue(vm.estado.value.mensaje!!.contains("expiró"))
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
}
