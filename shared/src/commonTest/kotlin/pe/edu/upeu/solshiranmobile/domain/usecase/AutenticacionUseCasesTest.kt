package pe.edu.upeu.solshiranmobile.domain.usecase

import kotlin.test.*
import kotlinx.coroutines.test.runTest
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.EstadiaRepository
import pe.edu.upeu.solshiranmobile.fixtures.*

class AutenticacionUseCasesTest {
    @Test fun clienteGuardaSesionTrasAutenticarse() = runTest {
        val repo = FakeAuthRepository()
        val sesion = IniciarSesionUseCase(repo)(" cliente@example.com ", "Clave123!")
        assertEquals(sesion, repo.guardada)
        assertEquals("CLIENTE", repo.sesion.value?.rol)
    }
    @Test fun personalNoObtieneSesionMovil() = runTest {
        for (rol in listOf("ADMIN", "TRABAJADOR", "RESTAURANTE", "DUENO")) {
            val repo = FakeAuthRepository().apply { respuesta = sesionPrueba(rol) }
            assertFailsWith<ErrorAplicacion> { IniciarSesionUseCase(repo)("persona@example.com", "Clave123!") }
            assertNull(repo.guardada)
        }
    }
    @Test fun sesionVencidaNoSeGuarda() = runTest {
        val repo = FakeAuthRepository().apply { respuesta = sesionPrueba(expiraEn = 1) }
        assertFailsWith<ErrorAplicacion> { IniciarSesionUseCase(repo)("cliente@example.com", "Clave123!") }
        assertNull(repo.guardada)
    }
    @Test fun recuperarNoExtiendeLaVigencia() = runTest {
        val repo = FakeAuthRepository().apply { guardada = sesionPrueba() }
        val original = repo.guardada!!.expiraEn
        assertEquals(original, RecuperarSesionUseCase(repo)()!!.expiraEn)
    }
    @Test fun recuperarSesionVencidaLaElimina() = runTest {
        val repo = FakeAuthRepository().apply { guardada = sesionPrueba(expiraEn = 1) }
        assertTrue(assertFailsWith<ErrorAplicacion> { RecuperarSesionUseCase(repo)() }.requiereLogin)
        assertNull(repo.guardada)
    }
    @Test fun sinEstadiaNoEquivaleASesionInvalida() = runTest {
        val repo = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        val estadias = object : EstadiaRepository { override suspend fun consultar(sesion: Sesion) = EstadiaActiva(emptyList()) }
        assertFalse(ConsultarEstadiaUseCase(repo, estadias)().activa)
        assertNotNull(repo.sesion.value)
    }
    @Test fun errorDeConexionNoSeConvierteEnSinEstadiaNiCierraSesion() = runTest {
        val repo = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        val estadias = object : EstadiaRepository { override suspend fun consultar(sesion: Sesion): EstadiaActiva = throw ErrorAplicacion("Sin conexión") }
        assertFailsWith<ErrorAplicacion> { ConsultarEstadiaUseCase(repo, estadias)() }
        assertNotNull(repo.sesion.value)
    }
    @Test fun rechazoDeTokenEnBackendCierraSesion() = runTest {
        val repo = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        val estadias = object : EstadiaRepository { override suspend fun consultar(sesion: Sesion): EstadiaActiva = throw ErrorAplicacion("Sesión expirada", true) }
        assertFailsWith<ErrorAplicacion> { ConsultarEstadiaUseCase(repo, estadias)() }
        assertNull(repo.sesion.value)
    }
    @Test fun admiteVariasEstadiasActivas() {
        val resultado = EstadiaActiva(listOf(Estadia(1,"RSS00001",1,"Sol","Ana"), Estadia(2,"RSS00002",2,"Luna","Ana")))
        assertTrue(resultado.activa)
        assertTrue(resultado.requiereSeleccion)
    }
}
