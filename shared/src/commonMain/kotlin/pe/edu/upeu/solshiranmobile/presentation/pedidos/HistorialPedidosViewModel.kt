package pe.edu.upeu.solshiranmobile.presentation.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.HistorialPedidos
import pe.edu.upeu.solshiranmobile.domain.model.PedidoDetalle
import pe.edu.upeu.solshiranmobile.domain.usecase.ConsultarHistorialPedidosUseCase

data class HistorialPedidosUiState(
    val cargando: Boolean = false,
    val historial: HistorialPedidos? = null,
    val error: String? = null,
    val pedidoAbierto: Long? = null,
    val detalle: PedidoDetalle? = null,
    val cargandoDetalle: Boolean = false,
    val errorDetalle: String? = null
)

class HistorialPedidosViewModel(private val consultar: ConsultarHistorialPedidosUseCase) : ViewModel() {
    private val actual = MutableStateFlow(HistorialPedidosUiState())
    val estado = actual.asStateFlow()
    private var consulta: Job? = null
    private var consultaDetalle: Job? = null
    private var paginaSolicitada = 0

    fun cargar(pagina: Int = 0) {
        consulta?.cancel()
        paginaSolicitada = pagina
        actual.update { it.copy(cargando = true, error = null) }
        consulta = viewModelScope.launch {
            try {
                val historial = consultar(pagina)
                actual.update { it.copy(cargando = false, historial = historial, error = null) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                actual.update { it.copy(cargando = false, error = (error as? ErrorAplicacion)?.mensajeUsuario
                    ?: "No se pudo cargar tu historial. Inténtalo nuevamente.") }
            }
        }
    }
    fun reintentar() = cargar(paginaSolicitada)

    fun abrirDetalle(idPedido: Long) {
        consultaDetalle?.cancel()
        actual.update { it.copy(pedidoAbierto = idPedido, detalle = null, errorDetalle = null) }
        actualizarDetalle()
    }

    fun actualizarDetalle() {
        val idPedido = actual.value.pedidoAbierto ?: return
        consultaDetalle?.cancel()
        actual.update { it.copy(cargandoDetalle = true, errorDetalle = null) }
        consultaDetalle = viewModelScope.launch {
            try {
                val detalle = consultar.detalle(idPedido)
                actual.update { if (it.pedidoAbierto == idPedido) it.copy(detalle = detalle, cargandoDetalle = false) else it }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                actual.update { if (it.pedidoAbierto == idPedido) it.copy(cargandoDetalle = false,
                    errorDetalle = (error as? ErrorAplicacion)?.mensajeUsuario
                        ?: "No se pudo cargar el pedido. Inténtalo nuevamente.") else it }
            }
        }
    }

    fun cerrarDetalle() {
        consultaDetalle?.cancel()
        actual.update { it.copy(pedidoAbierto = null, detalle = null, cargandoDetalle = false, errorDetalle = null) }
    }
}
