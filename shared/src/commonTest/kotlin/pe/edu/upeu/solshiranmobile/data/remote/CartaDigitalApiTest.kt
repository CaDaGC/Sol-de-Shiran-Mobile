package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlin.test.*
import kotlinx.coroutines.test.runTest
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion

class CartaDigitalApiTest {
    @Test
    fun consultaCategoriasConTokenYReserva() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { peticion ->
            assertEquals("/api/restaurante/locales/3/categorias", peticion.url.encodedPath)
            assertEquals("Bearer cliente", peticion.headers[HttpHeaders.Authorization])
            assertEquals("4", peticion.url.parameters["idReserva"])
            respond(
                """[{"idCategoria":7,"idRestaurante":3,"nombre":"Jugos","tipo":"BEBIDA"}]""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        })
        try {
            val api = RestauranteApiService(cliente, ConfiguracionApi("http://pruebas"))
            val categoria = api.categoriasCarta("cliente", 3, 4).single()
            assertEquals(7L, categoria.idCategoria)
            assertEquals("BEBIDA", categoria.tipo)
        } finally {
            cliente.close()
        }
    }

    @Test
    fun consultaProductosConFiltrosYAdmiteResultadosVacios() = runTest {
        val cliente = HttpClientFactory.crear(MockEngine { peticion ->
            assertEquals("/api/restaurante/locales/3/productos", peticion.url.encodedPath)
            assertEquals("Bearer cliente", peticion.headers[HttpHeaders.Authorization])
            assertEquals("4", peticion.url.parameters["idReserva"])
            assertEquals("7", peticion.url.parameters["idCategoria"])
            assertEquals("BEBIDA", peticion.url.parameters["tipo"])
            respond("[]", headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        })
        try {
            val api = RestauranteApiService(cliente, ConfiguracionApi("http://pruebas"))
            assertTrue(api.productosCarta("cliente", 3, 4, 7, "BEBIDA").isEmpty())
        } finally {
            cliente.close()
        }
    }

    @Test
    fun distingueSesionExpiradaDeFaltaDeEstadiaOSeleccion() = runTest {
        for (estado in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden, HttpStatusCode.Conflict)) {
            val cliente = HttpClientFactory.crear(MockEngine { respond("{}", estado) })
            try {
                val api = RestauranteApiService(cliente, ConfiguracionApi("http://pruebas"))
                val error = assertFailsWith<ErrorAplicacion> { api.categoriasCarta("cliente", 3, 4) }
                assertEquals(estado.value, error.estadoHttp)
                assertEquals(estado == HttpStatusCode.Unauthorized, error.requiereLogin)
            } finally {
                cliente.close()
            }
        }
    }
}
