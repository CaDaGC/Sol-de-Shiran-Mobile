package pe.edu.upeu.solshiranmobile.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.edu.upeu.solshiranmobile.domain.model.Sesion
import pe.edu.upeu.solshiranmobile.navigation.DestinoPrincipal

@Composable
fun SeccionPendienteScreen(destino: DestinoPrincipal, sesion: Sesion, volver: () -> Unit, salir: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(destino.titulo, style = MaterialTheme.typography.headlineMedium)
        if (destino == DestinoPrincipal.PERFIL) {
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(sesion.nombreUsuario, style = MaterialTheme.typography.titleLarge)
                Text(sesion.correo)
                Text("Cuenta de cliente", style = MaterialTheme.typography.bodySmall)
            } }
        }
        Text(when (destino) {
            DestinoPrincipal.RESTAURANTES -> "La selección de restaurantes estará disponible próximamente."
            DestinoPrincipal.CARRITO -> "El carrito estará disponible al habilitar los pedidos."
            DestinoPrincipal.PEDIDOS -> "El historial y seguimiento de tus pedidos estarán disponibles próximamente."
            else -> "La información completa de tu perfil estará disponible próximamente."
        }, style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(onClick = volver) { Text("Volver al inicio") }
        if (destino == DestinoPrincipal.PERFIL) TextButton(onClick = salir) { Text("Cerrar sesión") }
    }
}
