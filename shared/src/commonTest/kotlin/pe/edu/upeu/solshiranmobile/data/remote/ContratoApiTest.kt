package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.engine.mock.*
import io.ktor.http.*
import io.ktor.http.content.TextContent
import kotlin.io.encoding.Base64
import kotlin.test.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import pe.edu.upeu.solshiranmobile.data.repository.PerfilRepositoryImpl
import pe.edu.upeu.solshiranmobile.fixtures.sesionPrueba
import pe.edu.upeu.solshiranmobile.data.mapper.aDominio
import pe.edu.upeu.solshiranmobile.data.remote.dto.LoginResponseDto
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion

class ContratoApiTest {
    @Test fun loginUsaRutaYContratoDelBackendActual() = runTest {
        val engine = MockEngine { peticion ->
            assertEquals("/api/v1/auth/login", peticion.url.encodedPath)
            val cuerpo = (peticion.body as TextContent).text
            assertTrue(cuerpo.contains("\"email\":\"cliente@example.com\""))
            assertTrue(cuerpo.contains("\"password\":\"Clave123!\""))
            respond("""{"token":"token","userId":7,"nombre":"Cliente","email":"cliente@example.com","rol":"CLIENTE"}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val cliente = HttpClientFactory.crear(engine)
        try { assertEquals(7L, AuthApiService(cliente, ConfiguracionApi("http://pruebas")).iniciarSesion("cliente@example.com", "Clave123!").userId) }
        finally { cliente.close() }
    }
    @Test fun estadiaUsaRutaSinV1YTokenDelCliente() = runTest {
        val engine = MockEngine { peticion ->
            assertEquals("/api/restaurante/estadia-activa/7", peticion.url.encodedPath)
            assertEquals("Bearer token-cliente", peticion.headers[HttpHeaders.Authorization])
            respond("""{"activa":false,"requiereSeleccion":false,"estadias":[]}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val cliente = HttpClientFactory.crear(engine)
        try { assertFalse(EstadiaApiService(cliente, ConfiguracionApi("http://pruebas")).consultar(7, "token-cliente").activa) }
        finally { cliente.close() }
    }
    @Test
    fun edicionMovilActualizaSoloUsuarioYUsaElCorreoVigente() = runTest {
        val metodos = mutableListOf<HttpMethod>()
        val engine = MockEngine { peticion ->
            metodos += peticion.method
            assertEquals("Bearer token-de-prueba", peticion.headers[HttpHeaders.Authorization])
            val nombre = if (peticion.method == HttpMethod.Get) {
                assertEquals("/api/v1/usuarios/me", peticion.url.encodedPath)
                "Anterior"
            } else {
                assertEquals(HttpMethod.Put, peticion.method)
                assertEquals("/api/v1/usuarios/7", peticion.url.encodedPath)
                assertEquals(
                    Json.parseToJsonElement("""{"nombreUsuario":"Nuevo","email":"vigente@example.com"}"""),
                    Json.parseToJsonElement((peticion.body as TextContent).text),
                )
                "Nuevo"
            }
            respond(
                """{"id":7,"nombreUsuario":"$nombre","email":"vigente@example.com"}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val cliente = HttpClientFactory.crear(engine)
        try {
            val repo = PerfilRepositoryImpl(PerfilApiService(cliente, ConfiguracionApi("http://pruebas")))
            val perfil = repo.guardarUsuario(sesionPrueba(), "Nuevo")
            assertEquals("Nuevo", perfil.usuario)
            assertEquals(listOf(HttpMethod.Get, HttpMethod.Put), metodos)
        } finally {
            cliente.close()
        }
    }

    @Test fun tokenRechazadoSolicitaNuevoLogin() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { respond("{}", HttpStatusCode.Unauthorized) })
        try { assertTrue(assertFailsWith<ErrorAplicacion> { EstadiaApiService(cliente, ConfiguracionApi("http://pruebas")).consultar(7, "vencido") }.requiereLogin) }
        finally { cliente.close() }
    }
    @Test fun cancelarConsultaNoSeMuestraComoErrorDeConexion() = runTest {
        assertFailsWith<CancellationException> { peticionSegura<Unit> { throw CancellationException() } }
    }
    @Test fun vigenciaDelTokenSeLimitaAUnaHora() {
        val payload = Base64.UrlSafe.encode("""{"userId":7,"iat":100,"exp":86500}""".encodeToByteArray()).trimEnd('=')
        val sesion = LoginResponseDto("e30." + payload + ".firma",7,"Cliente","cliente@example.com","ROLE_CLIENTE").aDominio()
        assertEquals(3700L, sesion.expiraEn)
        assertEquals("CLIENTE", sesion.rol)
    }
}
