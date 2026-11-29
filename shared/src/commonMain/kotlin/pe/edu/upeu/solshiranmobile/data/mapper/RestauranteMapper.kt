package pe.edu.upeu.solshiranmobile.data.mapper
import io.ktor.http.URLBuilder
import pe.edu.upeu.solshiranmobile.data.remote.dto.*
import pe.edu.upeu.solshiranmobile.domain.model.*

fun EstadiaDto.aEstadia() = Estadia(idReserva, codigoReserva, idCabana, nombreCabana, nombreHuesped)
fun RestauranteDto.aRestaurante(origen: String): Restaurante {
    if (idRestaurante <= 0 || nombre.isBlank() || estado != "ACTIVO") throw ErrorAplicacion("La información del restaurante no es válida.")
    return Restaurante(idRestaurante, nombre, especialidad, horarioAtencion, resolverImagenRestaurante(imagenUrl, origen))
}

internal fun resolverImagenRestaurante(imagenUrl: String?, origen: String): String? =
    imagenUrl?.takeIf { it.isNotBlank() }?.let { ruta ->
        if (ruta.startsWith("/")) origen + ruta
        else {
            val url = URLBuilder(ruta)
            val servidor = URLBuilder(origen)
            if (url.host in listOf("localhost", "127.0.0.1", "10.0.2.2")) {
                url.host = servidor.host
                url.protocol = servidor.protocol
                url.port = servidor.port
            }
            url.buildString()
        }
    }
fun InicioRestaurantesDto.aInicio(origen: String): InicioRestaurantes {
    val activas = estadias.aDominio().estadias
    if (entrega != null && activas.none { it.idReserva == entrega.idReserva }) throw ErrorAplicacion("La cabaña seleccionada ya no corresponde a una estadía activa.")
    return InicioRestaurantes(activas, entrega?.aEstadia(), restaurantes.map { it.aRestaurante(origen) })
}
