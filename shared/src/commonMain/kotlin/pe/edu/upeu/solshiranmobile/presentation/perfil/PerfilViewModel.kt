package pe.edu.upeu.solshiranmobile.presentation.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.PerfilHuesped
import pe.edu.upeu.solshiranmobile.domain.usecase.GestionarPerfilUseCase

data class PerfilUiState(
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val perfil: PerfilHuesped? = null,
    val usuarioEnEdicion: String? = null,
    val error: String? = null,
    val aviso: String? = null
)

class PerfilViewModel(private val gestionar: GestionarPerfilUseCase) : ViewModel() {
    private val actual = MutableStateFlow(PerfilUiState())
    val estado = actual.asStateFlow()
    private var consultando = false

    fun cargar() {
        if (consultando || actual.value.guardando || actual.value.usuarioEnEdicion != null) return
        consultando = true
        actual.update { it.copy(cargando = true, error = null, aviso = null) }
        viewModelScope.launch {
            try { actual.update { it.copy(cargando = false, perfil = gestionar.consultar()) } }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { actual.update { it.copy(cargando = false, error = mensaje(error)) } }
            finally { consultando = false }
        }
    }

    fun editar() {
        actual.update { it.copy(usuarioEnEdicion = it.perfil?.usuario, error = null, aviso = null) }
    }

    fun cancelar() {
        actual.update { it.copy(usuarioEnEdicion = null, error = null) }
    }

    fun cambiarUsuario(usuario: String) {
        actual.update {
            if (it.usuarioEnEdicion == null || it.guardando) it
            else it.copy(usuarioEnEdicion = usuario, error = null)
        }
    }

    fun guardar() {
        val usuario = actual.value.usuarioEnEdicion ?: return
        if (actual.value.guardando) return
        actual.update { it.copy(guardando = true, error = null, aviso = null) }
        viewModelScope.launch {
            try {
                val guardado = gestionar.guardarUsuario(usuario)
                actual.update { it.copy(guardando = false, perfil = guardado, usuarioEnEdicion = null,
                    aviso = "Nombre de usuario guardado.") }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { actual.update { it.copy(guardando = false,
                error = (error as? ErrorAplicacion)?.mensajeUsuario ?: "No se pudo guardar el nombre de usuario. Inténtalo nuevamente.") } }
        }
    }

    private fun mensaje(error: Exception) = (error as? ErrorAplicacion)?.mensajeUsuario
        ?: "No se pudo cargar el perfil. Inténtalo nuevamente."
}
