package pe.edu.upeu.solshiranmobile.presentation.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.edu.upeu.solshiranmobile.domain.model.PerfilHuesped

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(modelo: PerfilViewModel, cerrando: Boolean, cerrarSesion: () -> Unit) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { modelo.cargar() }
    PullToRefreshBox(
        isRefreshing = estado.cargando,
        onRefresh = { if (!cerrando) modelo.cargar() },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Mi perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            estado.aviso?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            val perfil = estado.perfil
            val usuarioEnEdicion = estado.usuarioEnEdicion
            if (perfil == null) {
                if (!estado.cargando) Button(onClick = modelo::cargar) { Text("Reintentar") }
            } else if (usuarioEnEdicion == null) {
                EncabezadoPerfil(perfil)
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Mi cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        DatoPerfil("Usuario", perfil.usuario)
                        DatoPerfil("Correo", perfil.email)
                    }
                }
                perfil.persona?.let { persona ->
                    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Datos personales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            DatoPerfil("Nombres", persona.nombres)
                            DatoPerfil("Apellidos", persona.apellidos)
                            DatoPerfil("Documento", "${persona.tipoDocumento} ${persona.numeroDocumento}")
                            DatoPerfil("Teléfono", persona.telefono)
                            DatoPerfil("Dirección", persona.direccion)
                        }
                    }
                }
                Button(onClick = modelo::editar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) { Text("Editar usuario") }
            } else {
                EncabezadoPerfil(perfil)
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Editar usuario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = usuarioEnEdicion,
                            onValueChange = modelo::cambiarUsuario,
                            label = { Text("Nombre de usuario") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !estado.guardando,
                            singleLine = true,
                        )
                        Text(
                            "Puedes actualizar el correo y los datos personales desde la web.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = modelo::guardar, enabled = !estado.guardando,
                        modifier = Modifier.weight(1f)) { Text("Guardar") }
                    OutlinedButton(onClick = modelo::cancelar, enabled = !estado.guardando,
                        modifier = Modifier.weight(1f)) { Text("Cancelar") }
                }
                if (estado.guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            OutlinedButton(
                onClick = cerrarSesion,
                enabled = !cerrando && !estado.guardando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(if (cerrando) "Cerrando sesión…" else "Cerrar sesión") }
        }
    }
}

@Composable
private fun EncabezadoPerfil(perfil: PerfilHuesped) {
    val nombre = perfil.persona?.let { "${it.nombres} ${it.apellidos}" } ?: perfil.usuario
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (perfil.fotoUrl != null) {
                SubcomposeAsyncImage(model = perfil.fotoUrl, contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop, modifier = Modifier.size(72.dp).clip(CircleShape),
                    loading = { InicialPerfil(nombre) }, error = { InicialPerfil(nombre) })
            } else InicialPerfil(nombre)
            Column(Modifier.weight(1f)) {
                Text(nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(perfil.email, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun InicialPerfil(nombre: String) {
    Box(Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center) {
        Text(nombre.take(1).uppercase(), style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
private fun DatoPerfil(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
