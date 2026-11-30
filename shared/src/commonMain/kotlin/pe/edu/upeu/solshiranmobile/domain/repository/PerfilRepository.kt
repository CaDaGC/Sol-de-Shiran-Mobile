package pe.edu.upeu.solshiranmobile.domain.repository

import pe.edu.upeu.solshiranmobile.domain.model.PerfilHuesped
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface PerfilRepository {
    suspend fun consultar(sesion: Sesion): PerfilHuesped
    suspend fun guardar(sesion: Sesion, perfil: PerfilHuesped): PerfilHuesped
}
