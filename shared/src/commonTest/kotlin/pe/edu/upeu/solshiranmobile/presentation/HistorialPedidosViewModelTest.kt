package pe.edu.upeu.solshiranmobile.presentation

import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.repository.HistorialPedidosRepository
import pe.edu.upeu.solshiranmobile.domain.usecase.ConsultarHistorialPedidosUseCase
import pe.edu.upeu.solshiranmobile.fixtures.*
import pe.edu.upeu.solshiranmobile.presentation.pedidos.HistorialPedidosViewModel
import pe.edu.upeu.solshiranmobile.presentation.pedidos.fechaPedidoLegible

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialPedidosViewModelTest {
    private fun pagina(numero: Int) = HistorialPedidos(listOf(PedidoResumen(numero+1L,"PED${numero+1}","Restaurante",
        "Cabaña Sol",7700,"NUEVO","EFECTIVO","PENDIENTE","2026-11-29T09:12:00",null)),numero,21,2,numero==0,numero==1)

    @Test fun conservaConsultaAnteriorYReintentaLaPaginaQueFallo() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth=FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        var falla=false; val solicitudes=mutableListOf<Int>()
        val repo=object:HistorialPedidosRepository {
            override suspend fun detalle(sesion:Sesion,idPedido:Long):PedidoDetalle = error("No se usa en esta prueba")
            override suspend fun consultar(sesion:Sesion,pagina:Int):HistorialPedidos {
                solicitudes.add(pagina)
                if(falla) throw ErrorAplicacion("Sin conexión")
                return pagina(pagina)
            }
        }
        val modelo=HistorialPedidosViewModel(ConsultarHistorialPedidosUseCase(auth,repo))
        val almacen=ViewModelStore().apply { put("historial",modelo) }
        try {
            modelo.cargar(); runCurrent(); assertEquals(0,modelo.estado.value.historial?.pagina)
            falla=true; modelo.cargar(1); runCurrent()
            assertEquals("Sin conexión",modelo.estado.value.error)
            assertEquals(0,modelo.estado.value.historial?.pagina)
            assertFalse(modelo.estado.value.cargando)
            falla=false; modelo.reintentar(); runCurrent()
            assertEquals(listOf(0,1,1),solicitudes)
            assertEquals(1,modelo.estado.value.historial?.pagina); assertNull(modelo.estado.value.error)
            modelo.cargar(0); runCurrent(); assertEquals(0,modelo.estado.value.historial?.pagina)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }

    @Test fun unaRespuestaAnteriorNoSobrescribeLaPaginaActual() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth=FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
        val espera=CompletableDeferred<Unit>()
        val repo=object:HistorialPedidosRepository {
            override suspend fun detalle(sesion:Sesion,idPedido:Long):PedidoDetalle = error("No se usa en esta prueba")
            override suspend fun consultar(sesion:Sesion,pagina:Int):HistorialPedidos {
                if(pagina==0) espera.await()
                return pagina(pagina)
            }
        }
        val modelo=HistorialPedidosViewModel(ConsultarHistorialPedidosUseCase(auth,repo))
        val almacen=ViewModelStore().apply { put("historial",modelo) }
        try {
            modelo.cargar(0); runCurrent(); assertTrue(modelo.estado.value.cargando)
            modelo.cargar(1); runCurrent(); espera.complete(Unit); runCurrent()
            assertEquals(1,modelo.estado.value.historial?.pagina); assertNull(modelo.estado.value.error)
        } finally { almacen.clear(); Dispatchers.resetMain() }
    }

    @Test fun historialNoExigeEstadiaActivaYRechazaPaginasNegativas() = runTest {
        val auth=FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }; var consultas=0
        val repo=object:HistorialPedidosRepository {
            override suspend fun detalle(sesion:Sesion,idPedido:Long):PedidoDetalle = error("No se usa en esta prueba")
            override suspend fun consultar(sesion:Sesion,pagina:Int):HistorialPedidos { consultas++; return pagina(pagina) }
        }
        val consultar=ConsultarHistorialPedidosUseCase(auth,repo)
        assertEquals(0,consultar().pagina)
        assertFailsWith<ErrorAplicacion> { consultar(-1) }; assertEquals(1,consultas)
        auth.cerrarSesion()
        assertTrue(assertFailsWith<ErrorAplicacion> { consultar() }.requiereLogin)
        assertEquals(1,consultas)
    }

    @Test fun fechaConSegundosFraccionariosSePresentaSinCambiarLaHoraDelServidor() {
        assertEquals("29/11/2026 · 09:12",fechaPedidoLegible("2026-11-29T09:12:30.123456"))
    }
}
