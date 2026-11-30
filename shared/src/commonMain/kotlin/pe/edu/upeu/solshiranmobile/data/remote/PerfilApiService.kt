package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.GuardarPerfilDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PerfilDto

class PerfilApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
    val origen: String get() = configuracion.origen
    suspend fun consultar(token: String): PerfilDto {
        val respuesta = cliente.get(configuracion.origen + "/api/v1/usuarios/me") { bearerAuth(token) }
        respuesta.exigirExito()
        return respuesta.body()
    }

    suspend fun guardar(token: String, id: Long, datos: GuardarPerfilDto): PerfilDto {
        val respuesta = cliente.put(configuracion.origen + "/api/v1/usuarios/$id") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(datos)
        }
        respuesta.exigirExito()
        return respuesta.body()
    }
}
