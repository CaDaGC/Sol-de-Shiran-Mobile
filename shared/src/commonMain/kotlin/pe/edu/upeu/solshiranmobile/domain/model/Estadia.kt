package pe.edu.upeu.solshiranmobile.domain.model

data class Estadia(
    val idReserva: Long,
    val codigoReserva: String,
    val idCabana: Long,
    val nombreCabana: String,
    val nombreHuesped: String,
)

data class EstadiaActiva(val estadias: List<Estadia>) {
    val activa: Boolean get() = estadias.isNotEmpty()
    val requiereSeleccion: Boolean get() = estadias.size > 1
}
