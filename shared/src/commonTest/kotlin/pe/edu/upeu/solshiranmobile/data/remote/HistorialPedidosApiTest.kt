package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*
import pe.edu.upeu.solshiranmobile.data.repository.HistorialPedidosRepositoryImpl
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.usecase.ConsultarHistorialPedidosUseCase
import pe.edu.upeu.solshiranmobile.fixtures.*

class HistorialPedidosApiTest {
    private val cabeceras = headersOf(HttpHeaders.ContentType,"application/json")
    private val cuerpo = """{"pedidos":[{"idPedido":21,"codigoPedido":"PED00021","idRestaurante":3,
        "nombreRestaurante":"El Campestre","idReserva":4,"nombreCabana":"Cabaña Verano",
        "montoTotal":31.05,"estadoPedido":"EN_PREPARACION","metodoPagoPresencial":"EFECTIVO",
        "estadoPago":"PENDIENTE","fechaPedido":"2026-11-29T09:12:30.123456","fechaEntrega":null,"motivoRechazo":null}],
        "pagina":1,"tamanio":20,"totalElementos":21,"totalPaginas":2,"primera":false,"ultima":true}"""

    @Test fun usaElIdDeSesionTokenYPaginacionDelContratoReal() = runTest {
        val cliente=HttpClientFactory.crear(MockEngine { peticion ->
            assertEquals(HttpMethod.Get,peticion.method)
            assertEquals("/api/pedidos/usuario/7",peticion.url.encodedPath)
            assertEquals("Bearer token-de-prueba",peticion.headers[HttpHeaders.Authorization])
            assertEquals("1",peticion.url.parameters["pagina"])
            assertEquals("20",peticion.url.parameters["tamanio"])
            assertNull(peticion.url.parameters["idReserva"])
            respond(cuerpo,HttpStatusCode.OK,cabeceras)
        })
        try {
            val repo=HistorialPedidosRepositoryImpl(PedidoApiService(cliente,ConfiguracionApi("http://pruebas")))
            val historial=repo.consultar(sesionPrueba(),1)
            assertEquals(1,historial.pagina); assertEquals(21L,historial.totalElementos)
            assertEquals(3105L,historial.pedidos.single().totalCentimos)
            assertEquals("EN_PREPARACION",historial.pedidos.single().estado)
            assertTrue(historial.ultima)
        } finally { cliente.close() }
    }

    @Test fun historialVacioEsUnaConsultaCorrecta() = runTest {
        val cliente=HttpClientFactory.crear(MockEngine { respond("""{"pedidos":[],"pagina":0,"tamanio":20,"totalElementos":0,"totalPaginas":0,"primera":true,"ultima":true}""",HttpStatusCode.OK,cabeceras) })
        try {
            val repo=HistorialPedidosRepositoryImpl(PedidoApiService(cliente,ConfiguracionApi("http://pruebas")))
            assertTrue(repo.consultar(sesionPrueba(),0).pedidos.isEmpty())
        } finally { cliente.close() }
    }

    @Test fun solo401SolicitaNuevoLoginMientras403ConservaLaSesion() = runTest {
        for(codigo in listOf(HttpStatusCode.Unauthorized,HttpStatusCode.Forbidden,HttpStatusCode.InternalServerError)) {
            val auth=FakeAuthRepository().apply { guardarSesion(sesionPrueba()) }
            val cliente=HttpClientFactory.crear(MockEngine { respond("{}",codigo,cabeceras) })
            try {
                val consultar=ConsultarHistorialPedidosUseCase(auth,HistorialPedidosRepositoryImpl(PedidoApiService(cliente,ConfiguracionApi("http://pruebas"))))
                val error=assertFailsWith<ErrorAplicacion> { consultar() }
                assertEquals(codigo.value,error.estadoHttp)
                if(codigo==HttpStatusCode.Unauthorized) { assertTrue(error.requiereLogin); assertNull(auth.sesion.value) }
                else { assertFalse(error.requiereLogin); assertNotNull(auth.sesion.value) }
            } finally { cliente.close() }
        }
    }

    @Test fun fallosDeRedORespuestaNoMuestranUnHistorialVacioFalso() = runTest {
        for(respuesta in listOf<String?>(null,"{",cuerpo.replace("31.05","-2.00"),cuerpo.replace("\"pagina\":1","\"pagina\":0"))) {
            val cliente=HttpClientFactory.crear(MockEngine {
                if(respuesta==null) error("Sin conexión")
                respond(respuesta,HttpStatusCode.OK,cabeceras)
            })
            try {
                val repo=HistorialPedidosRepositoryImpl(PedidoApiService(cliente,ConfiguracionApi("http://pruebas")))
                assertFailsWith<ErrorAplicacion> { repo.consultar(sesionPrueba(),1) }
            } finally { cliente.close() }
        }
    }
}
