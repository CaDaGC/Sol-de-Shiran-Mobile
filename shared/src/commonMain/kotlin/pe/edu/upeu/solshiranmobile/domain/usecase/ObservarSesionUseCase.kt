package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

class ObservarSesionUseCase(private val repositorio: AuthRepository) {
    operator fun invoke() = repositorio.sesion
}
