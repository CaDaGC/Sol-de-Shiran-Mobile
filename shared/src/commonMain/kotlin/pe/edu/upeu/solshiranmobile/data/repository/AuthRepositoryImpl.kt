package pe.edu.upeu.solshiranmobile.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pe.edu.upeu.solshiranmobile.data.local.AlmacenSesion
import pe.edu.upeu.solshiranmobile.data.mapper.aDominio
import pe.edu.upeu.solshiranmobile.data.remote.AuthApiService
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository

class AuthRepositoryImpl(private val api: AuthApiService, private val almacen: AlmacenSesion) : AuthRepository {
    private val actual = MutableStateFlow<Sesion?>(null)
    override val sesion = actual.asStateFlow()
    override suspend fun autenticar(correo: String, contrasena: String): Sesion = peticionSegura { api.iniciarSesion(correo, contrasena).aDominio() }
    override suspend fun guardarSesion(sesion: Sesion) { almacen.guardar(sesion); actual.value = sesion }
    override suspend fun recuperarSesion(): Sesion? = almacen.recuperar().also { actual.value = it }
    override suspend fun cerrarSesion() { try { almacen.borrar() } finally { actual.value = null } }
}
