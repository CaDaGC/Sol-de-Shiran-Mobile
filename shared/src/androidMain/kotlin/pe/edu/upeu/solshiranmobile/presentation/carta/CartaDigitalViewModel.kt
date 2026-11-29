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
import pe.edu.upeu.solshiranmobile.domain.model.TipoCarta
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.usecase.conSesionCliente
import pe.edu.upeu.solshiranmobile.navigation.CartaDigital

data class CartaDigitalUiState(
    val categorias: List<CategoriaCarta> = emptyList(),
    val productos: List<ProductoCarta> = emptyList(),
    val idCategoria: Long? = null,
    val tipo: TipoCarta? = null,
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
        cargar(null, null)
    }

    fun filtrar(idCategoria: Long?, tipo: TipoCarta?) {
        val filtro = actual.value
        if (filtro.idCategoria == idCategoria && filtro.tipo == tipo) return
        cargar(idCategoria, tipo)
    }

    fun reintentar() {
        val filtro = actual.value
        cargar(filtro.idCategoria, filtro.tipo)
    }

    private fun cargar(idCategoria: Long?, tipo: TipoCarta?) {
        consulta?.cancel()
        actual.update {
            it.copy(
                idCategoria = idCategoria,
                tipo = tipo,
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
                        actual.update { it.copy(categorias = categorias) }
                    }
                    carta.productos(sesion, ruta.idRestaurante, ruta.idReserva, idCategoria, tipo)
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
