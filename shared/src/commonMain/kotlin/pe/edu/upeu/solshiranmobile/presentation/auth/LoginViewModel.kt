package pe.edu.upeu.solshiranmobile.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.usecase.IniciarSesionUseCase

class LoginViewModel(private val iniciarSesion: IniciarSesionUseCase) : ViewModel() {
    private val actual = MutableStateFlow(LoginUiState())
    val estado = actual.asStateFlow()
    fun cambiarCorreo(valor: String) { actual.update { it.copy(correo = valor, errorCorreo = null, error = null) } }
    fun cambiarContrasena(valor: String) { actual.update { it.copy(contrasena = valor, errorContrasena = null, error = null) } }
    fun alternarContrasena() { actual.update { it.copy(verContrasena = !it.verContrasena) } }
    fun ingresar() {
        val datos = actual.value
        if (datos.cargando) return
        val errorCorreo = when {
            datos.correo.isBlank() -> "Ingresa tu correo electrónico."
            !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(datos.correo.trim()) -> "Ingresa un correo electrónico válido."
            else -> null
        }
        val errorContrasena = if (datos.contrasena.isBlank()) "Ingresa tu contraseña." else null
        actual.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena, error = null) }
        if (errorCorreo != null || errorContrasena != null) return
        viewModelScope.launch {
            actual.update { it.copy(cargando = true) }
            try {
                iniciarSesion(datos.correo, datos.contrasena)
                actual.update { it.copy(contrasena = "", verContrasena = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ErrorAplicacion) {
                actual.update { it.copy(error = error.mensajeUsuario) }
            } catch (_: Exception) {
                actual.update { it.copy(error = "No se pudo guardar la sesión. Inténtalo nuevamente.") }
            } finally {
                actual.update { it.copy(cargando = false) }
            }
        }
    }
}
