package pe.edu.upeu.solshiranmobile.presentation.carta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.solshiranmobile.data.repository.CartaDigitalRepository
import pe.edu.upeu.solshiranmobile.domain.model.CategoriaCarta
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.usecase.conSesionCliente
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital

data class CartaDigitalUiState(
    val categorias: List<CategoriaCarta> = emptyList(),
    val productos: List<ProductoCarta> = emptyList(),
    val idCategoria: Long? = null,
    val cargando: Boolean = true,
    val error: ErrorAplicacion? = null
)

class CartaDigitalViewModel(
    private val ruta: CartaDigital,
    private val autenticacion: AuthRepository,
    private val carta: CartaDigitalRepository
) : ViewModel() {
    private val actual = MutableStateFlow(CartaDigitalUiState())
    val estado = actual.asStateFlow()
    private var consulta: Job? = null
    private var categoriasCargadas = false

    init {
        cargar(null)
    }

    fun filtrar(idCategoria: Long?) {
        val filtro = actual.value
        if (filtro.idCategoria == idCategoria) return
        cargar(idCategoria)
    }

    fun reintentar() {
        val filtro = actual.value
        cargar(filtro.idCategoria)
    }

    fun actualizarCarta() {
        if (actual.value.cargando) return
        categoriasCargadas = false
        reintentar()
    }

    private fun cargar(idCategoria: Long?) {
        consulta?.cancel()
        actual.update {
            it.copy(
                idCategoria = idCategoria,
                productos = emptyList(),
                cargando = true,
                error = null
            )
        }
        consulta = viewModelScope.launch {
            try {
                val productos = conSesionCliente(autenticacion) { sesion ->
                    if (!categoriasCargadas) {
                        val categorias = carta.categorias(sesion, ruta.idRestaurante, ruta.idReserva)
                        ensureActive()
                        categoriasCargadas = true
                        val categoriaVigente = idCategoria?.takeIf { id -> categorias.any { it.id == id } }
                        actual.update { it.copy(categorias = categorias, idCategoria = categoriaVigente) }
                    }
                    carta.productos(sesion, ruta.idRestaurante, ruta.idReserva, actual.value.idCategoria, null)
                }
                ensureActive()
                actual.update { it.copy(productos = productos, cargando = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ErrorAplicacion) {
                ensureActive()
                actual.update { it.copy(cargando = false, error = error) }
            }
        }
    }
}
