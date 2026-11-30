package pe.edu.upeu.solshiranmobile.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal

@Composable
fun SeccionPendienteScreen(destino: DestinoPrincipal, sesion: Sesion, volver: () -> Unit, salir: () -> Unit) {
    val paleta = MaterialTheme.colorScheme
    val esPerfil = destino == DestinoPrincipal.PERFIL

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        HorizontalDivider(color = paleta.outline.copy(alpha = 0.45f))
        if (esPerfil) {
            val iniciales = sesion.nombreUsuario.split(Regex("\\s+"))
                .filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }
            Surface(
                modifier = Modifier.size(88.dp),
                shape = CircleShape,
                color = paleta.primary,
                contentColor = paleta.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(iniciales, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(sesion.nombreUsuario, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Text(sesion.correo, textAlign = TextAlign.Center)
                Text("Cuenta de cliente", style = MaterialTheme.typography.labelLarge, color = paleta.primary)
            }
        } else {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = paleta.secondaryContainer,
                contentColor = paleta.onSurface,
            ) {
                Box(Modifier.width(148.dp).height(100.dp), contentAlignment = Alignment.Center) {
                    IconoApp(when (destino) {
                        DestinoPrincipal.CARRITO -> TipoIcono.CARRITO
                        DestinoPrincipal.PEDIDOS -> TipoIcono.PEDIDOS
                        else -> TipoIcono.RESTAURANTES
                    }, modifier = Modifier.size(44.dp))
                }
            }
        }
        Text(
            when (destino) {
                DestinoPrincipal.RESTAURANTES -> "La selección de restaurantes estará disponible próximamente."
                DestinoPrincipal.CARRITO -> "El carrito estará disponible al habilitar los pedidos."
                DestinoPrincipal.PEDIDOS -> "El historial y seguimiento de tus pedidos estarán disponibles próximamente."
                else -> "La información completa de tu perfil estará disponible próximamente."
            },
            style = if (esPerfil) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        HorizontalDivider(color = paleta.outline.copy(alpha = 0.45f))
        Button(
            onClick = volver,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Volver al inicio") }
        if (esPerfil) {
            OutlinedButton(
                onClick = salir,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text("Cerrar sesión") }
        }
    }
}
