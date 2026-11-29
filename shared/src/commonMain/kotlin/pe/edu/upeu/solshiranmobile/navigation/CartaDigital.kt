package pe.edu.upeu.solshiranmobile.navigation

import kotlinx.serialization.Serializable

@Serializable
data class CartaDigital(val idRestaurante: Long, val idReserva: Long, val nombreRestaurante: String)
