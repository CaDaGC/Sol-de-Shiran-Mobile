package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.PerfilHuesped
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.repository.PerfilRepository

class GestionarPerfilUseCase(private val auth: AuthRepository, private val perfiles: PerfilRepository) {
    suspend fun consultar() = conSesionCliente(auth) { perfiles.consultar(it) }

    suspend fun guardar(perfil: PerfilHuesped) = conSesionCliente(auth) { sesion ->
        if (perfil.id != sesion.idUsuario) throw ErrorAplicacion("No se puede modificar este perfil.")
        if (perfil.usuario.isBlank() || perfil.usuario.length > 80 ||
            !perfil.email.matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")))
            throw ErrorAplicacion("Ingresa un usuario y correo válidos.")
        val persona = perfil.persona
        if (persona != null && (listOf(persona.nombres, persona.apellidos, persona.tipoDocumento,
                persona.numeroDocumento, persona.telefono, persona.direccion).any { it.isBlank() } ||
            persona.nombres.length > 100 || persona.apellidos.length > 100 ||
            persona.tipoDocumento.length > 20 || persona.numeroDocumento.length > 20 ||
            persona.telefono.length > 20 || persona.direccion.length > 255))
            throw ErrorAplicacion("Completa tus datos personales antes de guardar.")
        perfiles.guardar(sesion, perfil)
    }
}
