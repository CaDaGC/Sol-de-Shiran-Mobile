package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.repository.PerfilRepository

class GestionarPerfilUseCase(private val auth: AuthRepository, private val perfiles: PerfilRepository) {
    suspend fun consultar() = conSesionCliente(auth) { perfiles.consultar(it) }

    suspend fun guardarUsuario(usuario: String) = conSesionCliente(auth) { sesion ->
        val nombre = usuario.trim()
        if (nombre.isEmpty() || nombre.length > 80) {
            throw ErrorAplicacion("Ingresa un nombre de usuario de 1 a 80 caracteres.")
        }
        perfiles.guardarUsuario(sesion, nombre)
    }
}
