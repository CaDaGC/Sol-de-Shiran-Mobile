package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.model.Carrito
import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.model.MAX_TOTAL_PEDIDO_CENTIMOS
import pe.edu.upeu.solshiranmobile.domain.model.PedidoConfirmado
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.repository.PedidoRepository

class EnviarPedidoUseCase(
    private val autenticacion: AuthRepository,
    private val pedidos: PedidoRepository
) {
    suspend operator fun invoke(carrito: Carrito): PedidoConfirmado {
        if (carrito.lineas.isEmpty() || carrito.metodoPago == null || carrito.claveSolicitud == null) {
            throw ErrorAplicacion("Agrega productos y selecciona un método de pago.", estadoHttp = 400)
        }
        if (carrito.totalCentimos > MAX_TOTAL_PEDIDO_CENTIMOS) {
            throw ErrorAplicacion("El importe del pedido supera el máximo admitido.", estadoHttp = 400)
        }
        return conSesionCliente(autenticacion) { pedidos.crear(it, carrito) }
    }
}
