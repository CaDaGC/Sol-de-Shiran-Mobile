package pe.edu.upeu.solshiranmobile.presentation.carrito

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.EntregaPedido
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.LineaCarrito
import pe.edu.upeu.solshiranmobile.domain.model.MAX_LINEAS_PEDIDO
import pe.edu.upeu.solshiranmobile.domain.model.maxIndicacionesPedido
import pe.edu.upeu.solshiranmobile.domain.model.MAX_TOTAL_PEDIDO_CENTIMOS
import pe.edu.upeu.solshiranmobile.domain.model.MetodoPagoPresencial
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.domain.model.enCentimos
import pe.edu.upeu.solshiranmobile.domain.usecase.EnviarPedidoUseCase

@Serializable
data class CarritoUiState(
    val carrito: Carrito? = null,
    val confirmado: PedidoConfirmado? = null,
    @Transient val enviando: Boolean = false,
    @Transient val error: String? = null
) {
    val puedeEditar: Boolean get() = !enviando && carrito?.claveSolicitud == null
}

enum class ResultadoAgregar { AGREGADO, OTRA_ENTREGA, ENVIO_PENDIENTE, LIMITE, NO_DISPONIBLE }

class CarritoViewModel(
    private val guardado: SavedStateHandle,
    private val enviarPedido: EnviarPedidoUseCase
) : ViewModel() {
    private val actual = MutableStateFlow(
        guardado.get<String>("carrito")?.let {
            runCatching { Json.decodeFromString<CarritoUiState>(it) }.getOrNull()
        } ?: CarritoUiState()
    )
    val estado = actual.asStateFlow()

    fun agregar(
        entrega: EntregaPedido,
        producto: ProductoCarta,
        reemplazar: Boolean = false
    ): ResultadoAgregar {
        val estado = actual.value
        if (!estado.puedeEditar) return ResultadoAgregar.ENVIO_PENDIENTE
        if (!producto.disponible || !producto.precio.isFinite() || producto.precio <= 0) {
            return ResultadoAgregar.NO_DISPONIBLE
        }
        val precio = producto.precio.enCentimos()
        if (precio !in 1..MAX_TOTAL_PEDIDO_CENTIMOS) return ResultadoAgregar.NO_DISPONIBLE

        val carrito = estado.carrito
        val mismaEntrega = carrito?.entrega?.let {
            it.idRestaurante == entrega.idRestaurante && it.idReserva == entrega.idReserva
        } == true
        if (carrito != null && !mismaEntrega && !reemplazar) return ResultadoAgregar.OTRA_ENTREGA

        val base = carrito?.takeIf { mismaEntrega } ?: Carrito(entrega, emptyList())
        val existente = base.lineas.firstOrNull { it.idProducto == producto.id }
        if (existente == null && base.lineas.size >= MAX_LINEAS_PEDIDO) return ResultadoAgregar.LIMITE
        val cantidad = (existente?.cantidad?.toLong() ?: 0) + 1
        val disponible = MAX_TOTAL_PEDIDO_CENTIMOS - (base.totalCentimos - (existente?.subtotalCentimos ?: 0))
        if (cantidad > Int.MAX_VALUE || cantidad > disponible / precio) return ResultadoAgregar.LIMITE

        val linea = LineaCarrito(
            idProducto = producto.id,
            nombre = producto.nombre,
            imagenUrl = producto.imagenUrl,
            precioCentimos = precio,
            tiempoPreparacionMin = producto.tiempoPreparacionMin,
            cantidad = cantidad.toInt(),
            observaciones = existente?.observaciones.orEmpty()
        )
        val lineas = if (existente == null) base.lineas + linea else {
            base.lineas.map { if (it.idProducto == linea.idProducto) linea else it }
        }
        val actualizado = base.copy(entrega = entrega, lineas = lineas)
        actualizar(CarritoUiState(carrito = actualizado))
        return ResultadoAgregar.AGREGADO
    }

    fun cambiarCantidad(idProducto: Long, incrementar: Boolean) {
        editar { carrito ->
            val lineas = carrito.lineas.mapNotNull {
                when {
                    it.idProducto != idProducto -> it
                    incrementar && it.cantidad == Int.MAX_VALUE -> it
                    incrementar -> it.copy(cantidad = it.cantidad + 1)
                    it.cantidad == 1 -> null
                    else -> it.copy(cantidad = it.cantidad - 1)
                }
            }
            carrito.copy(lineas = lineas)
        }
    }

    fun cambiarIndicaciones(indicaciones: String) {
        editar { carrito ->
            carrito.copy(
                indicaciones = indicaciones.take(maxIndicacionesPedido),
                lineas = carrito.lineas.map { it.copy(observaciones = "") },
            )
        }
    }

    fun elegirPago(metodo: MetodoPagoPresencial) = editar { it.copy(metodoPago = metodo) }

    fun descartarPendiente(reservaNoVigente: Boolean) {
        val estado = actual.value
        if (reservaNoVigente && !estado.enviando && estado.carrito?.claveSolicitud != null) {
            actualizar(CarritoUiState())
        }
    }

    fun cerrarConfirmacion() {
        if (actual.value.confirmado != null) actualizar(CarritoUiState())
    }

    @OptIn(ExperimentalUuidApi::class)
    fun enviar(entregaVigente: Boolean) {
        val estado = actual.value
        val carrito = estado.carrito ?: return
        if (estado.enviando || carrito.metodoPago == null || !entregaVigente) return

        val solicitud = carrito.copy(claveSolicitud = carrito.claveSolicitud ?: Uuid.random().toString())
        actualizar(estado.copy(carrito = solicitud, enviando = true, error = null))
        viewModelScope.launch {
            try {
                val confirmado = enviarPedido(solicitud)
                actualizar(CarritoUiState(confirmado = confirmado))
            } catch (error: ErrorAplicacion) {
                val rechazado = error.estadoHttp in listOf(400, 403, 404, 409, 422)
                actualizar(
                    CarritoUiState(
                        carrito = if (rechazado) carrito.copy(claveSolicitud = null) else solicitud,
                        error = error.mensajeUsuario
                    )
                )
            }
        }
    }

    private fun editar(cambio: (Carrito) -> Carrito) {
        val estado = actual.value
        if (!estado.puedeEditar) return
        val carrito = estado.carrito ?: return
        val actualizado = cambio(carrito)
        if (actualizado.totalCentimos > MAX_TOTAL_PEDIDO_CENTIMOS) {
            actualizar(estado.copy(error = "El importe del pedido supera el máximo admitido."))
            return
        }
        actualizar(CarritoUiState(carrito = actualizado.takeIf { it.lineas.isNotEmpty() }))
    }

    private fun actualizar(estado: CarritoUiState) {
        guardado["carrito"] = Json.encodeToString(estado)
        actual.value = estado
    }
}

data class AccionesCarritoCarta(
    val puedeAgregar: Boolean,
    val agregar: (ProductoCarta, Boolean) -> ResultadoAgregar
)
