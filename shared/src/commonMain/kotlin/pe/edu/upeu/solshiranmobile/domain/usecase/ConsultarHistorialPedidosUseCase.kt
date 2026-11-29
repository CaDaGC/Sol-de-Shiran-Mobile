package pe.edu.upeu.solshiranmobile.domain.usecase

import pe.edu.upeu.solshiranmobile.domain.model.ErrorAplicacion
import pe.edu.upeu.solshiranmobile.domain.repository.AuthRepository
import pe.edu.upeu.solshiranmobile.domain.repository.HistorialPedidosRepository

class ConsultarHistorialPedidosUseCase(private val autenticacion: AuthRepository,
                                      private val historial: HistorialPedidosRepository) {
    suspend operator fun invoke(pagina: Int = 0) = conSesionCliente(autenticacion) {
        if (pagina < 0) throw ErrorAplicacion("La página solicitada no es válida.", estadoHttp = 400)
        historial.consultar(it, pagina)
    }
}
