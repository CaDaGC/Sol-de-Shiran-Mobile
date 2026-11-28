package pe.edu.upeu.solshiranmobile.data.local

import pe.edu.upeu.solshiranmobile.domain.model.Sesion

interface AlmacenSesion {
    suspend fun guardar(sesion: Sesion)
    suspend fun recuperar(): Sesion?
    suspend fun borrar()
}
