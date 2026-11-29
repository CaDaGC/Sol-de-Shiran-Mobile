package pe.edu.upeu.solshiranmobile.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import kotlin.test.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.PedidoRepository
import pe.edu.upeu.solshiranmobile.domain.usecase.EnviarPedidoUseCase
import pe.edu.upeu.solshiranmobile.fixtures.FakeAuthRepository
import pe.edu.upeu.solshiranmobile.fixtures.sesionPrueba
import pe.edu.upeu.solshiranmobile.presentation.carrito.CarritoViewModel
import pe.edu.upeu.solshiranmobile.presentation.carrito.ResultadoAgregar

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoViewModelTest {
    private val entrega = EntregaPedido(3, "El Campestre", 4, "Cabaña Verano")
    private val trucha = ProductoCarta(9, 1, "Trucha", null, 35.95, true, null, 20)
    private val confirmado = PedidoConfirmado("PED00001", "El Campestre", "Cabaña Verano", 3595)

    @Test
    fun agrupaProductosCalculaElTotalYExigeConfirmarOtraEntrega() {
        val vm = CarritoViewModel(SavedStateHandle(), EnviarPedidoUseCase(FakeAuthRepository(), RepositorioPrueba()))
        assertEquals(ResultadoAgregar.NO_DISPONIBLE, vm.agregar(entrega, trucha.copy(disponible = false)))
        assertEquals(ResultadoAgregar.AGREGADO, vm.agregar(entrega, trucha))
        assertEquals(ResultadoAgregar.AGREGADO, vm.agregar(entrega, trucha))
        vm.cambiarObservaciones(trucha.id, "a".repeat(256))
        assertEquals(255, vm.estado.value.carrito?.lineas?.single()?.observaciones?.length)
        assertEquals(7190L, vm.estado.value.carrito?.totalCentimos)
        assertEquals(20, vm.estado.value.carrito?.tiempoPreparacionMin)

        val otraEntrega = entrega.copy(idReserva = 5, nombreCabana = "Cabaña Luna")
        assertEquals(ResultadoAgregar.OTRA_ENTREGA, vm.agregar(otraEntrega, trucha))
        assertEquals(entrega, vm.estado.value.carrito?.entrega)
        assertEquals(ResultadoAgregar.AGREGADO, vm.agregar(otraEntrega, trucha, reemplazar = true))
        assertEquals(otraEntrega, vm.estado.value.carrito?.entrega)
        assertEquals(1L, vm.estado.value.carrito?.cantidad)
        vm.cambiarCantidad(trucha.id, incrementar = false)
        assertNull(vm.estado.value.carrito)
    }

    @Test
    fun evitaDobleEnvioYReutilizaLaClaveInclusoAlRestaurarElCarrito() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val almacen = ViewModelStore()
        try {
            val auth = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
            val primeraRespuesta = CompletableDeferred<PedidoConfirmado>()
            val repo = RepositorioPrueba { intento ->
                if (intento == 1) primeraRespuesta.await() else confirmado
            }
            val usarCaso = EnviarPedidoUseCase(auth, repo)
            val guardado = SavedStateHandle()
            val vm = CarritoViewModel(guardado, usarCaso)
            almacen.put("carrito", vm)

            vm.agregar(entrega, trucha)
            vm.enviar(entregaVigente = true)
            vm.elegirPago(MetodoPagoPresencial.EFECTIVO)
            vm.enviar(entregaVigente = false)
            runCurrent()
            assertTrue(repo.solicitudes.isEmpty())

            vm.enviar(entregaVigente = true)
            vm.enviar(entregaVigente = true)
            runCurrent()
            assertEquals(1, repo.solicitudes.size)
            assertTrue(vm.estado.value.enviando)
            primeraRespuesta.completeExceptionally(ErrorAplicacion("Se perdió la conexión."))
            runCurrent()
            assertFalse(vm.estado.value.puedeEditar)
            assertEquals("Se perdió la conexión.", vm.estado.value.error)

            val restaurado = CarritoViewModel(guardado, usarCaso)
            almacen.put("restaurado", restaurado)
            assertNotNull(restaurado.estado.value.carrito?.claveSolicitud)
            restaurado.cambiarCantidad(trucha.id, incrementar = true)
            restaurado.enviar(entregaVigente = true)
            runCurrent()
            assertEquals(2, repo.solicitudes.size)
            assertEquals(repo.solicitudes[0], repo.solicitudes[1])
            assertNull(restaurado.estado.value.carrito)
            assertEquals(confirmado, restaurado.estado.value.confirmado)
        } finally {
            almacen.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun permiteCorregirUnPedidoRechazadoYGeneraOtraClave() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val almacen = ViewModelStore()
        try {
            val auth = FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
            val repo = RepositorioPrueba { intento ->
                if (intento == 1) throw ErrorAplicacion("Actualiza el pedido.", estadoHttp = 409)
                confirmado
            }
            val vm = CarritoViewModel(SavedStateHandle(), EnviarPedidoUseCase(auth, repo))
            almacen.put("carrito", vm)
            vm.agregar(entrega, trucha)
            vm.elegirPago(MetodoPagoPresencial.TARJETA_POS)
            vm.enviar(entregaVigente = true)
            runCurrent()
            assertTrue(vm.estado.value.puedeEditar)
            assertEquals("Actualiza el pedido.", vm.estado.value.error)
            vm.cambiarObservaciones(trucha.id, "Con limón")
            vm.enviar(entregaVigente = true)
            runCurrent()
            assertNotEquals(repo.solicitudes[0].claveSolicitud, repo.solicitudes[1].claveSolicitud)
            assertEquals("Con limón", repo.solicitudes[1].lineas.single().observaciones)
            assertEquals(confirmado, vm.estado.value.confirmado)
        } finally {
            almacen.clear()
            Dispatchers.resetMain()
        }
    }

    private class RepositorioPrueba(
        private val responder: suspend (Int) -> PedidoConfirmado = { error("Envío inesperado") }
    ) : PedidoRepository {
        val solicitudes = mutableListOf<Carrito>()

        override suspend fun crear(sesion: Sesion, carrito: Carrito): PedidoConfirmado {
            solicitudes += carrito
            return responder(solicitudes.size)
        }
    }
}
