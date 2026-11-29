package pe.edu.upeu.solshiranmobile.data.remote.dto
import kotlinx.serialization.Serializable

@Serializable
data class RestauranteDto(val idRestaurante: Long, val nombre: String, val especialidad: String? = null, val horarioAtencion: String? = null, val imagenUrl: String? = null, val estado: String)
@Serializable
data class InicioRestaurantesDto(val estadias: EstadiaActivaDto, val entrega: EstadiaDto? = null, val restaurantes: List<RestauranteDto>)
@Serializable
data class SeleccionRestauranteDto(val entrega: EstadiaDto, val restaurante: RestauranteDto)
