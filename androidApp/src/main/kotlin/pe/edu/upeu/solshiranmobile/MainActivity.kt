package pe.edu.upeu.solshiranmobile

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pe.edu.upeu.solshiranmobile.presentation.carta.CartaDigitalScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        solicitarRedLocalDePrueba()
        setContent {
            App(
                pantallaCarta = { ruta, volver, carrito -> CartaDigitalScreen(ruta, volver, carrito) },
                webPublica = BuildConfig.API_URL.trimEnd('/').takeIf { it.startsWith("https://") },
            )
        }
    }

    private fun solicitarRedLocalDePrueba() {
        if (!BuildConfig.DEBUG || Build.VERSION.SDK_INT < 37) return
        if (Uri.parse(BuildConfig.API_URL).host != "10.0.2.2") return

        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        if (checkSelfPermission(permiso) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(permiso), 100)
        }
    }
}
