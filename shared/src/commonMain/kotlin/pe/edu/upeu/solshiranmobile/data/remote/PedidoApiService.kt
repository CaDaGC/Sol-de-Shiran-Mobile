package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.edu.upeu.solshiranmobile.data.remote.dto.CrearPedidoDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PedidoConfirmadoDto

class PedidoApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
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
