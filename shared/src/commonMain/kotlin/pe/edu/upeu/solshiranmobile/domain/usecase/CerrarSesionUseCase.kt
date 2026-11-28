package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

class CerrarSesionUseCase(private val repositorio: AuthRepository) {
    suspend operator fun invoke() = repositorio.cerrarSesion()
}
