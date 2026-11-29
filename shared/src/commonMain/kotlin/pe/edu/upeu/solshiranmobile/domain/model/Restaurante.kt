package pe.edu.upeu.solshiranmobile.domain.model

data class Restaurante(val idRestaurante: Long, val nombre: String, val especialidad: String?, val horarioAtencion: String?, val imagenUrl: String?)
data class InicioRestaurantes(val estadias: List<Estadia>, val entrega: Estadia?, val restaurantes: List<Restaurante>)
data class SeleccionRestaurante(val entrega: Estadia, val restaurante: Restaurante)
