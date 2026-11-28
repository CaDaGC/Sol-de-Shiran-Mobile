package pe.edu.upeu.solshiranmobile.data.mapper

import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlinx.serialization.json.*
import pe.edu.upeu.solshiranmobile.data.remote.dto.LoginResponseDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.SesionGuardadaDto
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

fun LoginResponseDto.aDominio(): Sesion {
    try {
        val partes = token.split('.')
        require(partes.size == 3 && userId > 0)
        val cuerpo = partes[1].padEnd(((partes[1].length + 3) / 4) * 4, '=')
        val claims = Json.parseToJsonElement(Base64.UrlSafe.decode(cuerpo).decodeToString()).jsonObject
        val exp = claims["exp"]?.jsonPrimitive?.longOrNull ?: error("Token sin expiración")
        require(claims["userId"]?.jsonPrimitive?.longOrNull == userId)
        val inicio = claims["iat"]?.jsonPrimitive?.longOrNull ?: Clock.System.now().epochSeconds
        val rolNormalizado = rol.trim().uppercase().removePrefix("ROLE_").let { if (it == "USUARIO") "CLIENTE" else it }
        return Sesion(token, userId, nombre.ifBlank { "Huésped" }, email, rolNormalizado, minOf(exp, inicio + 3600))
    } catch (_: Exception) {
        throw ErrorAplicacion("El servidor devolvió una sesión no válida. Inténtalo nuevamente.")
    }
}

fun Sesion.aPersistencia() = SesionGuardadaDto(token, idUsuario, nombreUsuario, correo, rol, expiraEn)
fun SesionGuardadaDto.aDominio() = Sesion(token, idUsuario, nombreUsuario, correo, rol, expiraEn)
