package pe.edu.upeu.solshiranmobile.presentation

import androidx.lifecycle.ViewModelStore
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.usecase.IniciarSesionUseCase
import pe.edu.upeu.solshiranmobile.fixtures.*
import pe.edu.upeu.solshiranmobile.presentation.auth.LoginViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @Test fun validaCorreoYCamposAntesDeLlamarAlServidor() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo = FakeAuthRepository(); val vm = LoginViewModel(IniciarSesionUseCase(repo)); val almacen = ViewModelStore().apply { put("login", vm) }
        try {
            vm.ingresar(); assertNotNull(vm.estado.value.errorCorreo); assertNotNull(vm.estado.value.errorContrasena)
            vm.cambiarCorreo("correo-invalido"); vm.cambiarContrasena("Clave123!"); vm.ingresar(); runCurrent()
            assertEquals(0, repo.llamadas)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
    @Test fun evitaDobleEnvioYLimpiaContrasenaTrasIngresar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val respuesta = CompletableDeferred<pe.edu.upeu.solshiranmobile.domain.model.Sesion>()
        val repo = FakeAuthRepository().apply { alAutenticar = { respuesta.await() } }
        val vm = LoginViewModel(IniciarSesionUseCase(repo)); val almacen = ViewModelStore().apply { put("login", vm) }
        try {
            vm.cambiarCorreo("cliente@example.com"); vm.cambiarContrasena("Clave123!"); vm.ingresar(); runCurrent()
            assertTrue(vm.estado.value.cargando); vm.ingresar(); runCurrent(); assertEquals(1, repo.llamadas)
            respuesta.complete(sesionPrueba()); runCurrent()
            assertEquals("", vm.estado.value.contrasena); assertFalse(vm.estado.value.cargando); assertNotNull(repo.guardada)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
    @Test fun muestraErrorDeCredencialesSinCrearSesion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo = FakeAuthRepository().apply { error = ErrorAplicacion("Correo o contraseña incorrectos.") }
        val vm = LoginViewModel(IniciarSesionUseCase(repo)); val almacen = ViewModelStore().apply { put("login", vm) }
        try {
            vm.cambiarCorreo("cliente@example.com"); vm.cambiarContrasena("incorrecta"); vm.ingresar(); runCurrent()
            assertEquals("Correo o contraseña incorrectos.", vm.estado.value.error); assertNull(repo.guardada)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }
}
