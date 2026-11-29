package pe.edu.upeu.solshiranmobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CategoriaCartaDto(
    val idCategoria: Long,
    val idRestaurante: Long,
    val nombre: String,
    val tipo: String
)

@Serializable
data class ProductoCartaDto(
    val idProducto: Long,
    val idRestaurante: Long,
    val idCategoria: Long,
    val nombreCategoria: String,
    val tipo: String,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    val tiempoPreparacionMin: Int? = null,
    val disponible: Boolean,
    val imagenUrl: String? = null
)
