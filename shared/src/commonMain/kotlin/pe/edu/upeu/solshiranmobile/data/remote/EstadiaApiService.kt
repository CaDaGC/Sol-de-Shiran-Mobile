package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.EstadiaActivaDto

class EstadiaApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
    suspend fun consultar(idUsuario: Long, token: String): EstadiaActivaDto {
        val respuesta = cliente.get(configuracion.origen + "/api/restaurante/estadia-activa/" + idUsuario) { bearerAuth(token) }
        respuesta.exigirExito()
        return respuesta.body()
    }
}
