package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import pe.edu.upeu.solshiranmobile.data.repository.PedidoRepositoryImpl
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.EntregaPedido
import pe.edu.upeu.solshiranmobile.domain.model.LineaCarrito
import pe.edu.upeu.solshiranmobile.domain.model.MetodoPagoPresencial
import pe.edu.upeu.solshiranmobile.fixtures.sesionPrueba

class PedidoApiTest {
    @Test
    fun enviaElContratoAutenticadoYUsaElTotalQueConfirmaElServidor() = runTest {
        val clave = "ab937132-cc51-4093-9587-65e73f27088b"
        for (estado in listOf(HttpStatusCode.Created, HttpStatusCode.OK)) {
            val cliente = HttpClientFactory.crear(MockEngine { solicitud ->
                assertEquals(HttpMethod.Post, solicitud.method)
                assertEquals("/api/pedidos", solicitud.url.encodedPath)
                assertEquals("Bearer token-de-prueba", solicitud.headers[HttpHeaders.Authorization])
                assertEquals(ContentType.Application.Json, solicitud.body.contentType?.withoutParameters())
                val cuerpo = (solicitud.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                assertEquals(
                    Json.parseToJsonElement(
                        """
                        {
                          "claveSolicitud":"$clave",
                          "idRestaurante":3,
                          "idReserva":4,
                          "metodoPagoPresencial":"YAPE_PLIN",
                          "detalles":[
                            {"idProducto":9,"cantidad":2,"observaciones":"Indicaciones del pedido: Avisar al llegar"},
                            {"idProducto":10,"cantidad":1,"observaciones":null}
                          ]
                        }
                        """.trimIndent()
                    ),
                    Json.parseToJsonElement(cuerpo)
                )
                respond(
                    """{"idPedido":20,"codigoPedido":"PED00020","nombreRestaurante":"El Campestre",
                        "nombreCabana":"Cabaña Verano","montoTotal":75.70,"estadoPedido":"NUEVO"}""",
                    estado,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            })
            try {
                val repo = PedidoRepositoryImpl(PedidoApiService(cliente, ConfiguracionApi("http://pruebas")))
                val carrito = Carrito(
                    EntregaPedido(3, "El Campestre", 4, "Cabaña Verano"),
                    listOf(
                        LineaCarrito(9, "Trucha", null, 3500, null, 2),
                        LineaCarrito(10, "Jugo", null, 600, null, observaciones = " ")
                    ),
                    MetodoPagoPresencial.YAPE_PLIN,
                    clave,
                    indicaciones = " Avisar al llegar "
                )
                val pedido = repo.crear(sesionPrueba(), carrito)
                assertEquals("PED00020", pedido.codigo)
                assertEquals("Cabaña Verano", pedido.nombreCabana)
                assertEquals(7570L, pedido.totalCentimos)
            } finally {
                cliente.close()
            }
        }
    }
}
