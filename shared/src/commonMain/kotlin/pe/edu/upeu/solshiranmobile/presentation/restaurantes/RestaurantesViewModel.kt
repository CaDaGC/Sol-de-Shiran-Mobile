package pe.edu.upeu.solshiranmobile.presentation.restaurantes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upeu.solshiranmobile.domain.model.*
import pe.edu.upeu.solshiranmobile.domain.usecase.*

data class RestaurantesUiState(val cargando: Boolean = true, val inicio: InicioRestaurantes? = null, val error: String? = null, val seleccionando: Long? = null, val seleccion: SeleccionRestaurante? = null)
class RestaurantesViewModel(private val consultar: ConsultarRestaurantesUseCase, private val seleccionar: SeleccionarRestauranteUseCase) : ViewModel() {
    private val actual = MutableStateFlow(RestaurantesUiState())
    val estado = actual.asStateFlow()
    private var consulta: Job? = null
    private var eleccion: Job? = null
    private var reserva: Long? = null
    fun cargar(idReserva: Long? = reserva) {
        consulta?.cancel()
        eleccion?.cancel()
        reserva = idReserva
        actual.update { it.copy(cargando = true, error = null, seleccion = null, seleccionando = null, inicio = null) }
        consulta = viewModelScope.launch {
            try {
                val inicio = consultar(idReserva)
                reserva = inicio.entrega?.idReserva
                actual.update { it.copy(cargando = false, inicio = inicio) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { actual.update { it.copy(cargando = false, error = (error as? ErrorAplicacion)?.mensajeUsuario ?: "No se pudieron cargar los restaurantes.") } }
        }
    }
    fun elegir(idRestaurante: Long) {
        val entrega = actual.value.inicio?.entrega ?: return
        if (actual.value.cargando || actual.value.seleccionando != null) return
        actual.update { it.copy(seleccionando = idRestaurante, error = null) }
        eleccion = viewModelScope.launch {
            try {
                val seleccion = seleccionar(idRestaurante, entrega.idReserva)
                actual.update { it.copy(seleccionando = null, seleccion = seleccion) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { actual.update { it.copy(seleccionando = null, error = (error as? ErrorAplicacion)?.mensajeUsuario ?: "No se pudo seleccionar el restaurante.") } }
        }
    }
    fun volver() { actual.update { it.copy(seleccion = null) } }
}
