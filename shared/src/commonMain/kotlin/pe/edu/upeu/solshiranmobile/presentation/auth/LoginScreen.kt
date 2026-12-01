package pe.edu.upeu.solshiranmobile.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import pe.edu.upeu.solshiranmobile.presentation.theme.PaisajeSolShiran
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
    crearCuenta: (() -> Unit)? = null,
) {
    val paleta = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxSize().background(paleta.background).safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)) {
                Box(
                    Modifier.fillMaxWidth().background(paleta.primary).padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(Res.drawable.logo_sol_shiran),
                        "Complejo Turístico Sol de Shirán",
                        Modifier.height(104.dp).width(224.dp),
                    )
                }
                PaisajeSolShiran(Modifier.fillMaxWidth().height(62.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Bienvenido", style = MaterialTheme.typography.headlineLarge)
            HorizontalDivider(Modifier.padding(top = 8.dp, bottom = 12.dp).width(48.dp), color = paleta.secondary)
            Text(
                "Inicia sesión para disfrutar de tu estadía",
                style = MaterialTheme.typography.bodyMedium,
                color = paleta.onSurface,
                modifier = Modifier.padding(bottom = 20.dp),
            )
            if (mensajeSesion != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Text(mensajeSesion, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = paleta.surfaceContainer,
                border = BorderStroke(1.dp, paleta.outline.copy(alpha = 0.45f)),
            ) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = estado.correo,
                        onValueChange = cambiarCorreo,
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        enabled = !estado.cargando,
                        isError = estado.errorCorreo != null,
                        supportingText = estado.errorCorreo?.let { error -> { Text(error) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = estado.contrasena,
                        onValueChange = cambiarContrasena,
                        label = { Text("Contraseña") },
                        singleLine = true,
                        enabled = !estado.cargando,
                        isError = estado.errorContrasena != null,
                        supportingText = estado.errorContrasena?.let { error -> { Text(error) } },
                        visualTransformation = if (estado.verContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = alternarContrasena, enabled = !estado.cargando) {
                                IconoApp(
                                    if (estado.verContrasena) TipoIcono.OJO_OCULTO else TipoIcono.OJO,
                                    if (estado.verContrasena) "Ocultar contraseña" else "Mostrar contraseña",
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { ingresar() }),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    estado.error?.let {
                        Text(
                            it,
                            color = paleta.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = ingresar,
                        enabled = !estado.cargando,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        if (estado.cargando) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = paleta.onPrimary, strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Ingresando…")
                        } else {
                            Text("Iniciar sesión")
                        }
                    }
                }
            }
            Text("Acceso para huéspedes con cuenta de cliente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
            if (crearCuenta != null) {
                TextButton(onClick = crearCuenta, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Crear cuenta en la web")
                }
            }
        }
    }
}
