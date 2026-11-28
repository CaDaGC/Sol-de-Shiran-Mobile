package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.LoginRequestDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.LoginResponseDto

class AuthApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
    suspend fun iniciarSesion(correo: String, contrasena: String): LoginResponseDto {
        val respuesta = cliente.post(configuracion.origen + "/api/v1/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(correo, contrasena))
        }
        respuesta.exigirExito(login = true)
        return respuesta.body()
    }
}
