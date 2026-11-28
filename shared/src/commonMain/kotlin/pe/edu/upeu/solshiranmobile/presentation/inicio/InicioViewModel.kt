package pe.edu.upeu.solshiranmobile.presentation.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.EstadiaActiva
import pe.edu.upeu.solshiranmobile.domain.usecase.ConsultarEstadiaUseCase

data class InicioUiState(val cargando: Boolean = true, val estadia: EstadiaActiva? = null, val error: String? = null)

class InicioViewModel(private val consultar: ConsultarEstadiaUseCase) : ViewModel() {
    private val actual = MutableStateFlow(InicioUiState())
    val estado = actual.asStateFlow()
    private var consultando = false
    fun verificar() {
        if (consultando) return
        consultando = true
        viewModelScope.launch {
            actual.update { it.copy(cargando = true, error = null, estadia = null) }
            try { actual.update { it.copy(estadia = consultar()) } }
            catch (error: CancellationException) { throw error }
            catch (error: ErrorAplicacion) { actual.update { it.copy(error = error.mensajeUsuario) } }
            catch (_: Exception) { actual.update { it.copy(error = "No se pudo verificar tu estadía. Inténtalo nuevamente.") } }
            finally { consultando = false; actual.update { it.copy(cargando = false) } }
        }
    }
}
