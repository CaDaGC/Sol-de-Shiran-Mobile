package pe.edu.upeu.solshiranmobile.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pe.edu.upeu.solshiranmobile.presentation.components.IconoApp
import pe.edu.upeu.solshiranmobile.presentation.components.TipoIcono
import solshiranmobile.shared.generated.resources.Res
import solshiranmobile.shared.generated.resources.logo_sol_shiran

@Composable
fun LoginScreen(
    estado: LoginUiState,
    mensajeSesion: String?,
    cambiarCorreo: (String) -> Unit,
    cambiarContrasena: (String) -> Unit,
    alternarContrasena: () -> Unit,
    ingresar: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding().imePadding(), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(Res.drawable.logo_sol_shiran), "Complejo Turístico Sol de Shirán", Modifier.height(100.dp).width(190.dp))
            Spacer(Modifier.height(24.dp))
            Text("Bienvenido", style = MaterialTheme.typography.headlineLarge)
            Text("Inicia sesión para disfrutar de tu estadía", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
            if (mensajeSesion != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Text(mensajeSesion, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            OutlinedTextField(value = estado.correo, onValueChange = cambiarCorreo, label = { Text("Correo electrónico") }, singleLine = true, enabled = !estado.cargando, isError = estado.errorCorreo != null,
                supportingText = { estado.errorCorreo?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = estado.contrasena, onValueChange = cambiarContrasena, label = { Text("Contraseña") }, singleLine = true, enabled = !estado.cargando, isError = estado.errorContrasena != null,
                supportingText = { estado.errorContrasena?.let { Text(it) } },
                visualTransformation = if (estado.verContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { IconButton(onClick = alternarContrasena, enabled = !estado.cargando) { IconoApp(if (estado.verContrasena) TipoIcono.OJO_OCULTO else TipoIcono.OJO, if (estado.verContrasena) "Ocultar contraseña" else "Mostrar contraseña") } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { ingresar() }), modifier = Modifier.fillMaxWidth())
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) }
            Button(onClick = ingresar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(top = 8.dp)) {
                if (estado.cargando) { CircularProgressIndicator(Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp); Spacer(Modifier.width(12.dp)); Text("Ingresando…") }
                else Text("Iniciar sesión")
            }
            Text("Acceso para huéspedes con cuenta de cliente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 20.dp))
        }
    }
}
