package pe.edu.upeu.solshiranmobile.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colores = lightColorScheme(
    primary = Color(0xFF315B3D), onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EEDD), onPrimaryContainer = Color(0xFF203D2E),
    secondary = Color(0xFF9A713E), secondaryContainer = Color(0xFFF1E4CA),
    background = Color(0xFFF7F7F2), surface = Color(0xFFF7F7F2),
    surfaceContainer = Color.White, onSurface = Color(0xFF203D2E),
    outline = Color(0xFF8A9C86), error = Color(0xFFAB392E),
)

@Composable
fun TemaSolShiran(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colores, content = contenido)
}
