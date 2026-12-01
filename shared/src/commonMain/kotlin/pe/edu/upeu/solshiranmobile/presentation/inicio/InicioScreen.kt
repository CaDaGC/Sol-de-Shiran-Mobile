package pe.edu.upeu.solshiranmobile.presentation.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import pe.edu.upeu.solshiranmobile.presentation.theme.PaisajeSolShiran
import androidx.compose.ui.unit.dp
import pe.edu.upeu.solshiranmobile.domain.model.Sesion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    sesion: Sesion,
    estado: InicioUiState,
    verificar: () -> Unit,
    irReservasWeb: (() -> Unit)? = null,
    irCatalogoWeb: (() -> Unit)? = null,
    irRestaurantes: () -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = estado.cargando,
        onRefresh = verificar,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)) {
                PaisajeSolShiran(Modifier.fillMaxWidth().height(84.dp))
                Surface(color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Text(
                        "Hola, " + sesion.nombreUsuario,
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
            when {
                estado.cargando -> Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) { CircularProgressIndicator(); Text("Estamos verificando tu estadía…") }
                }
                estado.error != null -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("No pudimos verificar tu estadía", style = MaterialTheme.typography.titleLarge)
                        Text(estado.error)
                        Button(onClick = verificar) { Text("Reintentar") }
                    }
                }
                estado.estadia?.activa == true -> {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) { Text("✓", Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) }
                                Text("Tu estadía está activa", style = MaterialTheme.typography.titleLarge)
                            }
                            Text("Tu check-in está registrado. ¡Disfruta de tu estancia!")
                            estado.estadia.estadias.forEach { estadia ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                Text(estadia.nombreCabana, style = MaterialTheme.typography.titleMedium)
                                Text("Reserva " + estadia.codigoReserva, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (estado.estadia.requiereSeleccion) Text("Tienes más de una estadía activa. Al pedir podrás elegir la cabaña de entrega.")
                        }
                    }
                    Button(onClick = irRestaurantes, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = MaterialTheme.shapes.medium) {
                        Text("Ir a restaurantes")
                    }
                }
                else -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Aún no tienes una estadía activa", style = MaterialTheme.typography.titleLarge)
                        Text("Puede que todavía no se haya registrado tu check-in. Para habilitar los pedidos debes estar dentro del periodo de tu estancia y tener el ingreso registrado.")
                        Text("Si ya llegaste al complejo, consulta con recepción.", style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(onClick = verificar) { Text("Verificar mi estadía") }
                    }
                }
            }
            if (irCatalogoWeb != null) {
                OutlinedButton(onClick = irCatalogoWeb, modifier = Modifier.fillMaxWidth()) {
                    Text("Ver cabañas y reservar en la web")
                }
            }
            if (irReservasWeb != null) {
                TextButton(onClick = irReservasWeb, modifier = Modifier.fillMaxWidth()) {
                    Text("Mis reservas en la web")
                }
            }
        }
    }
}
