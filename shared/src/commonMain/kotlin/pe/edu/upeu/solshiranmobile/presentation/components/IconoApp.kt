package pe.edu.upeu.solshiranmobile.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class TipoIcono { INICIO, RESTAURANTES, CARRITO, PEDIDOS, PERFIL, VOLVER, OJO, OJO_OCULTO }

@Composable
fun IconoApp(tipo: TipoIcono, descripcion: String? = null, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    val trazado = remember(tipo) {
        val datos = when (tipo) {
            TipoIcono.INICIO -> "M3 10L12 2l9 8v11h-7v-7h-4v7H3z"
            TipoIcono.RESTAURANTES -> "M3 2h2v7h2V2h2v7h2V2h2v8c0 2-2 4-4 4v8H7v-8c-2 0-4-2-4-4zM19 2h2v20h-2v-8h-3V7c0-3 1-5 3-5z"
            TipoIcono.CARRITO -> "M2 3h3l2 12h12l3-9H6l1 2h12l-2 5H9L7 3zM11 20a2 2 0 1 1-4 0 2 2 0 0 1 4 0M20 20a2 2 0 1 1-4 0 2 2 0 0 1 4 0"
            TipoIcono.PEDIDOS -> "M5 2h14v20l-3-2-4 2-4-2-3 2zM8 6v2h8V6zM8 11v2h8v-2zM8 16v2h6v-2z"
            TipoIcono.PERFIL -> "M12 2a5 5 0 1 1 0 10 5 5 0 0 1 0-10M3 22v-3c0-4 4-6 9-6s9 2 9 6v3h-2v-3c0-2-3-4-7-4s-7 2-7 4v3z"
            TipoIcono.VOLVER -> "M11 3l2 2-6 6h15v2H7l6 6-2 2L1 12z"
            TipoIcono.OJO -> "M12 4C5 4 1 12 1 12s4 8 11 8 11-8 11-8-4-8-11-8zM12 7a5 5 0 1 1 0 10 5 5 0 0 1 0-10M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6"
            TipoIcono.OJO_OCULTO -> "M3 2L2 3l19 19 1-1zM12 4c7 0 11 8 11 8l-4 5-2-2 3-3s-3-6-8-6L9 7 7 5zM2 9l2 2-1 1s3 6 9 6l3-1 2 2-5 1C5 20 1 12 1 12z"
        }
        PathParser().parsePathString(datos).toPath()
    }
    Canvas(modifier.size(24.dp).semantics { if (descripcion != null) contentDescription = descripcion }) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) { drawPath(trazado, color) }
    }
}
