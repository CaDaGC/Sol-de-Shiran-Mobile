package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.edu.upeu.solshiranmobile.data.remote.dto.CrearPedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PedidoConfirmadoDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.HistorialPedidosDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PedidoDetalleDto

class PedidoApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
    suspend fun detalle(token: String, idPedido: Long): PedidoDetalleDto {
        val respuesta = cliente.get(configuracion.origen + "/api/pedidos/$idPedido") {
            bearerAuth(token)
        }
        respuesta.exigirExito()
        return respuesta.body()
    }

    suspend fun historial(token: String, idUsuario: Long, pagina: Int): HistorialPedidosDto {
        val respuesta = cliente.get(configuracion.origen + "/api/pedidos/usuario/$idUsuario") {
            bearerAuth(token)
            parameter("pagina", pagina)
            parameter("tamanio", 20)
        }
        respuesta.exigirExito()
        return respuesta.body()
    }

    suspend fun crear(token: String, pedido: CrearPedidoDto): PedidoConfirmadoDto {
        val respuesta = cliente.post(configuracion.origen + "/api/pedidos") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(pedido)
        }
        respuesta.exigirExito()
        return respuesta.body()
    }
}
