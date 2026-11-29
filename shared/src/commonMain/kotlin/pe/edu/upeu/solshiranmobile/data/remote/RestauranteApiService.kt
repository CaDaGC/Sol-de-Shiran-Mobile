package pe.edu.upeu.solshiranmobile.data.remote
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.*

class RestauranteApiService(private val cliente: HttpClient, private val configuracion: ConfiguracionApi) {
    suspend fun consultar(token: String, idReserva: Long?): InicioRestaurantesDto {
        val respuesta = cliente.get(configuracion.origen + "/api/restaurante/inicio") {
            bearerAuth(token)
            idReserva?.let { parameter("idReserva", it) }
        }
        respuesta.exigirExito()
        return respuesta.body()
    }
    suspend fun seleccionar(token: String, idRestaurante: Long, idReserva: Long): SeleccionRestauranteDto {
        val respuesta = cliente.get(configuracion.origen + "/api/restaurante/locales/" + idRestaurante) {
            bearerAuth(token)
            parameter("idReserva", idReserva)
        }
        respuesta.exigirExito()
        return respuesta.body()
    }
}
