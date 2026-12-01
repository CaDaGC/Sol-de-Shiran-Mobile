package pe.edu.upeu.solshiranmobile.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.edu.upeu.solshiranmobile.getPlatform

private val colores = lightColorScheme(
    primary = Color(0xFF315B3D), onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EEDD), onPrimaryContainer = Color(0xFF203D2E),
    secondary = Color(0xFF9A713E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1E4CA), onSecondaryContainer = Color(0xFF203D2E),
    background = Color(0xFFF7F7F2), onBackground = Color(0xFF203D2E),
    surface = Color(0xFFF7F7F2),
    surfaceContainer = Color.White, onSurface = Color(0xFF203D2E),
    outline = Color(0xFF8A9C86), error = Color(0xFFAB392E),
)

private val base = Typography()
private val tipografiaAndroid = Typography(
    headlineLarge = base.headlineLarge.copy(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp,
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp, lineHeight = 38.sp,
    ),
    headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(lineHeight = 25.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private val tipografiaIos = Typography(
    headlineLarge = base.headlineLarge.copy(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.4).sp,
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp, lineHeight = 34.sp,
    ),
    headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(lineHeight = 24.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private val formas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
internal fun PaisajeSolShiran(modifier: Modifier) {
    val paleta = MaterialTheme.colorScheme
    Canvas(modifier) {
        val ancho = size.width
        val alto = size.height
        drawRect(paleta.secondaryContainer)
        drawCircle(paleta.secondary, alto * 0.15f, Offset(ancho * 0.76f, alto * 0.32f))
        drawPath(Path().apply {
            moveTo(0f, alto * 0.78f)
            cubicTo(ancho * 0.24f, alto * 0.18f, ancho * 0.38f, alto * 0.40f, ancho * 0.56f, alto * 0.68f)
            cubicTo(ancho * 0.78f, alto * 0.95f, ancho * 0.86f, alto * 0.43f, ancho, alto * 0.58f)
            lineTo(ancho, alto)
            lineTo(0f, alto)
            close()
        }, paleta.outline)
        drawPath(Path().apply {
            moveTo(0f, alto * 0.88f)
            cubicTo(ancho * 0.23f, alto * 1.05f, ancho * 0.51f, alto * 0.38f, ancho * 0.73f, alto * 0.74f)
            quadraticTo(ancho * 0.88f, alto * 0.96f, ancho, alto * 0.83f)
            lineTo(ancho, alto)
            lineTo(0f, alto)
            close()
        }, paleta.primary)
    }
}

@Composable
fun TemaSolShiran(contenido: @Composable () -> Unit) {
    val ios = getPlatform().name.startsWith("iOS", ignoreCase = true)
    MaterialTheme(
        colorScheme = colores,
        typography = if (ios) tipografiaIos else tipografiaAndroid,
        shapes = formas,
        content = contenido,
    )
}
