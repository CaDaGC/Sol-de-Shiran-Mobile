package pe.edu.upeu.solshiranmobile.data.remote

import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion

suspend fun HttpResponse.exigirExito(login: Boolean = false) {
    if (status.value in 200..299) return
    if (status.value == 401) throw ErrorAplicacion(if (login) "Correo o contraseña incorrectos." else "Tu sesión expiró. Inicia sesión nuevamente.", !login, status.value)
    if (status.value >= 500) throw ErrorAplicacion("El servicio no está disponible en este momento. Vuelve a intentarlo.", estadoHttp = status.value)
    val detalle = runCatching { Json.parseToJsonElement(bodyAsText()).jsonObject["detail"]?.jsonPrimitive?.contentOrNull }.getOrNull()
    throw ErrorAplicacion(detalle ?: if (status.value == 403) "Tu cuenta no tiene permiso para acceder a esta función." else "No se pudo completar la solicitud.", estadoHttp = status.value)
}

suspend fun <T> peticionSegura(operacion: suspend () -> T): T = try {
    operacion()
} catch (error: CancellationException) {
    throw error
} catch (error: ErrorAplicacion) {
    throw error
} catch (_: SerializationException) {
    throw ErrorAplicacion("No se pudo interpretar la respuesta del servidor. Inténtalo nuevamente.")
} catch (_: Exception) {
    throw ErrorAplicacion("No se pudo conectar con el servidor. Revisa tu conexión e inténtalo nuevamente.")
}
