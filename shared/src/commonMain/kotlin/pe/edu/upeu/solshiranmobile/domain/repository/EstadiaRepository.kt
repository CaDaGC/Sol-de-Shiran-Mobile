package pe.edu.upeu.solshiranmobile.domain.repository

import pe.edu.upeu.solshiranmobile.domain.model.EstadiaActiva
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface EstadiaRepository {
    suspend fun consultar(sesion: Sesion): EstadiaActiva
}
