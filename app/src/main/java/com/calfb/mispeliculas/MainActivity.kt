package com.calfb.mispeliculas
import com.calfb.mispeliculas.screens.PeliculaScreen
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calfb.mispeliculas.screens.LoginScreen
import com.calfb.mispeliculas.screens.RegisterScreen
import com.calfb.mispeliculas.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFFFC107),
                    onPrimary = Color.Black
                )
            ) {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding()) { App() }
                }
            }
        }
    }
}

@Composable
fun App(vm: AuthViewModel = viewModel()) {
    var enRegistro by rememberSaveable { mutableStateOf(false) }
    val correo = vm.correoUsuario

    when {
        correo != null -> PeliculaScreen(correo, salir = {
            enRegistro = false
            vm.cerrarSesion()
        })
        enRegistro -> RegisterScreen(vm) {
            vm.limpiarError()
            enRegistro = false
        }
        else -> LoginScreen(vm) {
            vm.limpiarError()
            enRegistro = true
        }
    }
}