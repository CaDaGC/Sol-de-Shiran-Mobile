package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlin.test.*
import kotlinx.coroutines.test.runTest
import pe.edu.upeu.solshiranmobile.data.mapper.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.*
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion

class RestaurantesApiTest {
    private val entrega = """{"idReserva":4,"codigoReserva":"RSS00004","idCabana":2,"nombreCabana":"Cabaña Sol","nombreHuesped":"Cliente"}"""
    private val local = """{"idRestaurante":3,"nombre":"El Campestre","especialidad":"Criolla","horarioAtencion":"08:00 a 22:00 (hora de Perú)","imagenUrl":"/api/restaurante/imagenes/locales/3","estado":"ACTIVO"}"""
    @Test fun inicioSinSeleccionNoEnviaReserva() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { solicitud ->
            assertEquals("/api/restaurante/inicio", solicitud.url.encodedPath)
            assertNull(solicitud.url.parameters["idReserva"])
            assertEquals("Bearer cliente", solicitud.headers[HttpHeaders.Authorization])
            respond("""{"estadias":{"activa":false,"requiereSeleccion":false,"estadias":[]},"entrega":null,"restaurantes":[]}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        })
        try {
            val inicio = RestauranteApiService(cliente, ConfiguracionApi("http://pruebas")).consultar("cliente", null).aInicio("http://pruebas")
            assertNull(inicio.entrega)
            assertTrue(inicio.restaurantes.isEmpty())
        } finally { cliente.close() }
    }
    @Test fun consultaConCabanaIncluyeReservaYMapeaImagenAlGateway() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { solicitud ->
            assertEquals("4", solicitud.url.parameters["idReserva"])
            respond("""{"estadias":{"activa":true,"requiereSeleccion":false,"estadias":[$entrega]},"entrega":$entrega,"restaurantes":[$local]}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        })
        try {
            val inicio = RestauranteApiService(cliente, ConfiguracionApi("http://10.0.2.2:8061")).consultar("cliente", 4).aInicio("http://10.0.2.2:8061")
            assertEquals(4L, inicio.entrega?.idReserva)
            assertEquals("http://10.0.2.2:8061/api/restaurante/imagenes/locales/3", inicio.restaurantes.single().imagenUrl)
        } finally { cliente.close() }
    }
    @Test fun seleccionarValidaEnServidorRestauranteYReserva() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { solicitud ->
            assertEquals("/api/restaurante/locales/3", solicitud.url.encodedPath)
            assertEquals("4", solicitud.url.parameters["idReserva"])
            assertEquals("Bearer cliente", solicitud.headers[HttpHeaders.Authorization])
            respond("""{"entrega":$entrega,"restaurante":$local}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        })
        try {
            assertEquals(3L, RestauranteApiService(cliente, ConfiguracionApi("http://pruebas")).seleccionar("cliente", 3, 4).restaurante.idRestaurante)
        } finally { cliente.close() }
    }
    @Test fun rechazoDeSesionNoSeConfundeConListaVacia() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { respond("{}", HttpStatusCode.Unauthorized) })
        try {
            assertTrue(assertFailsWith<ErrorAplicacion> { RestauranteApiService(cliente, ConfiguracionApi("http://pruebas")).consultar("cliente", null) }.requiereLogin)
        } finally { cliente.close() }
    }
    @Test fun imagenLocalSeAdaptaAlEmuladorYDriveSeConserva() {
        val dto = RestauranteDto(3, "Local", imagenUrl = "http://localhost:8061/api/restaurante/imagenes/locales/3", estado = "ACTIVO")
        assertEquals("http://10.0.2.2:8061/api/restaurante/imagenes/locales/3", dto.aRestaurante("http://10.0.2.2:8061").imagenUrl)
        assertEquals("https://drive.google.com/foto", dto.copy(imagenUrl = "https://drive.google.com/foto").aRestaurante("http://10.0.2.2:8061").imagenUrl)
    }
}
