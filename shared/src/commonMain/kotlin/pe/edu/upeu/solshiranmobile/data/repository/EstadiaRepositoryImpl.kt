package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.mapper.aDominio
import pe.edu.upeu.solshiranmobile.data.remote.EstadiaApiService
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.EstadiaRepository

class EstadiaRepositoryImpl(private val api: EstadiaApiService) : EstadiaRepository {
    override suspend fun consultar(sesion: Sesion) = peticionSegura { api.consultar(sesion.idUsuario, sesion.token).aDominio() }
}
