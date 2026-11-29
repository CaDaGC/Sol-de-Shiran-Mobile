package pe.edu.upeu.solshiranmobile.domain.model

enum class TipoCarta { COMIDA, BEBIDA }

data class CategoriaCarta(val id: Long, val nombre: String, val tipo: TipoCarta?)

data class ProductoCarta(
    val id: Long,
    val idCategoria: Long,
    val nombre: String,
    val descripcion: String?,
    val precio: Double,
    val disponible: Boolean,
    val imagenUrl: String?,
    val tiempoPreparacionMin: Int? = null
)
