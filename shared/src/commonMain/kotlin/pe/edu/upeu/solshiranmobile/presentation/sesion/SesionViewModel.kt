package pe.edu.upeu.solshiranmobile.presentation.sesion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Clock
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.usecase.*

data class SesionUiState(val comprobando: Boolean = true, val sesion: Sesion? = null, val mensaje: String? = null, val cerrando: Boolean = false)

class SesionViewModel(
    observar: ObservarSesionUseCase,
    private val recuperar: RecuperarSesionUseCase,
    private val cerrar: CerrarSesionUseCase,
) : ViewModel() {
    private val actual = MutableStateFlow(SesionUiState())
    val estado = actual.asStateFlow()
    private var vencimiento: Job? = null
    private var salidaVoluntaria = false
    init {
        viewModelScope.launch {
            observar().collect { sesion ->
                val expirada = actual.value.sesion != null && sesion == null && !salidaVoluntaria
                actual.update { it.copy(sesion = sesion, mensaje = if (expirada) "Tu sesión expiró o dejó de ser válida. Inicia sesión nuevamente." else if (sesion != null) null else it.mensaje) }
                if (sesion == null) salidaVoluntaria = false
                vencimiento?.cancel()
                if (sesion != null) vencimiento = viewModelScope.launch {
                    delay(((sesion.expiraEn - Clock.System.now().epochSeconds) * 1000).coerceAtLeast(0))
                    actual.update { it.copy(mensaje = "Tu sesión expiró. Inicia sesión nuevamente.") }
                    cerrar()
                }
            }
        }
        viewModelScope.launch {
            try { recuperar() }
            catch (error: CancellationException) { throw error }
            catch (error: ErrorAplicacion) { actual.update { it.copy(mensaje = error.mensajeUsuario) } }
            catch (_: Exception) { actual.update { it.copy(mensaje = "No se pudo recuperar la sesión. Inicia sesión nuevamente.") } }
            finally { actual.update { it.copy(comprobando = false) } }
        }
    }
    fun cerrarSesion() {
        if (actual.value.cerrando || salidaVoluntaria) return
        salidaVoluntaria = true
        viewModelScope.launch {
            actual.update { it.copy(cerrando = true, mensaje = null) }
            try { cerrar() }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { actual.update { it.copy(mensaje = "No se pudo completar el cierre de sesión.") } }
            finally { actual.update { it.copy(cerrando = false) } }
        }
    }
    fun validarVigencia() {
        val sesion = actual.value.sesion ?: return
        if (!sesion.estaVigente(Clock.System.now().epochSeconds)) {
            viewModelScope.launch { actual.update { it.copy(mensaje = "Tu sesión expiró. Inicia sesión nuevamente.") }; cerrar() }
        }
    }
}
