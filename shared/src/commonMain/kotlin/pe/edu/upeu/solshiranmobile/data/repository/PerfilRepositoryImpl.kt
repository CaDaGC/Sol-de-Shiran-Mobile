package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.remote.PerfilApiService
import pe.edu.upeu.solshiranmobile.data.remote.dto.GuardarPerfilDto
import pe.edu.upeu.solshiranmobile.data.remote.dto.PerfilDto
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.DatosPersonales
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.PerfilHuesped
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.PerfilRepository

class PerfilRepositoryImpl(private val api: PerfilApiService) : PerfilRepository {
    override suspend fun consultar(sesion: Sesion) = peticionSegura {
        api.consultar(sesion.token).aPerfil(sesion.idUsuario, api.origen)
    }

    override suspend fun guardarUsuario(sesion: Sesion, usuario: String) = peticionSegura {
        // El contrato de actualización exige el correo vigente y permite omitir los datos personales.
        val perfilActual = consultar(sesion)
        val datos = GuardarPerfilDto(usuario, perfilActual.email)
        api.guardar(sesion.token, sesion.idUsuario, datos).aPerfil(sesion.idUsuario, api.origen)
    }
}

private fun PerfilDto.aPerfil(idEsperado: Long, origen: String): PerfilHuesped {
    if (id != idEsperado) throw ErrorAplicacion("El perfil recibido no corresponde a tu cuenta.")
    return PerfilHuesped(id, nombreUsuario, email, persona?.let {
        DatosPersonales(it.id, it.nombres, it.apellidos, it.tipoDocumento,
            it.numeroDocumento, it.telefono, it.direccion)
    }, fotoPerfil?.takeIf { it.isNotBlank() }?.let { if (it.startsWith('/')) origen + it else it })
}
