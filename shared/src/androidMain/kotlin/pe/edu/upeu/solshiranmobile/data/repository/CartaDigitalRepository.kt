package pe.edu.upeu.solshiranmobile.data.repository

import pe.edu.upeu.solshiranmobile.data.mapper.resolverImagenRestaurante
import pe.edu.upeu.solshiranmobile.data.remote.ConfiguracionApi
import pe.edu.upeu.solshiranmobile.data.remote.RestauranteApiService
import pe.edu.upeu.solshiranmobile.data.remote.peticionSegura
import pe.edu.upeu.solshiranmobile.domain.model.CategoriaCarta
import pe.edu.upeu.solshiranmobile.domain.model.ProductoCarta
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.domain.model.TipoCarta

class CartaDigitalRepository(
    private val api: RestauranteApiService,
    private val configuracion: ConfiguracionApi
) {
    suspend fun categorias(sesion: Sesion, idRestaurante: Long, idReserva: Long): List<CategoriaCarta> =
        peticionSegura {
            api.categoriasCarta(sesion.token, idRestaurante, idReserva)
                .map { categoria ->
                    CategoriaCarta(
                        categoria.idCategoria,
                        categoria.nombre,
                        TipoCarta.entries.firstOrNull { it.name == categoria.tipo }
                    )
                }
        }

    suspend fun productos(
        sesion: Sesion,
        idRestaurante: Long,
        idReserva: Long,
        idCategoria: Long?,
        tipo: TipoCarta?
    ): List<ProductoCarta> = peticionSegura {
        api.productosCarta(
            sesion.token, idRestaurante, idReserva, idCategoria, tipo?.name
        ).map { producto ->
            ProductoCarta(
                id = producto.idProducto,
                idCategoria = producto.idCategoria,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                precio = producto.precio,
                disponible = producto.disponible,
                imagenUrl = resolverImagenRestaurante(producto.imagenUrl, configuracion.origen),
                tiempoPreparacionMin = producto.tiempoPreparacionMin
            )
        }
    }
}
