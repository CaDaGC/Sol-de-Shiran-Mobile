package pe.edu.upeu.solshiranmobile.data.mapper

import pe.edu.upeu.solshiranmobile.data.remote.dto.EstadiaActivaDto
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.Estadia
import pe.edu.upeu.solshiranmobile.domain.model.EstadiaActiva

fun EstadiaActivaDto.aDominio(): EstadiaActiva {
    if (activa != estadias.isNotEmpty() || estadias.any { it.idReserva <= 0 || it.idCabana <= 0 }) {
        throw ErrorAplicacion("No se pudo verificar la información de tu estadía. Inténtalo nuevamente.")
    }
    return EstadiaActiva(estadias.map { Estadia(it.idReserva, it.codigoReserva, it.idCabana, it.nombreCabana, it.nombreHuesped) })
}
