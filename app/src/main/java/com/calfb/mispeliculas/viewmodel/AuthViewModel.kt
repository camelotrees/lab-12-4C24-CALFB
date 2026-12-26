package com.calfb.mispeliculas.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    var correoUsuario by mutableStateOf(auth.currentUser?.email)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun iniciarSesion(correo: String, clave: String) {
        if (!validar(correo, clave)) return
        cargando = true
        auth.signInWithEmailAndPassword(correo.trim(), clave)
            .addOnCompleteListener { tarea ->
                cargando = false
                if (tarea.isSuccessful) correoUsuario = auth.currentUser?.email
                else error = traducir(tarea.exception)
            }
    }

    fun registrar(correo: String, clave: String, confirmacion: String) {
        if (!validar(correo, clave)) return
        if (clave != confirmacion) {
            error = "Las contraseñas no coinciden"
            return
        }
        cargando = true
        auth.createUserWithEmailAndPassword(correo.trim(), clave)
            .addOnCompleteListener { tarea ->
                cargando = false
                if (tarea.isSuccessful) correoUsuario = auth.currentUser?.email
                else error = traducir(tarea.exception)
            }
    }

    fun cerrarSesion() {
        auth.signOut()
        correoUsuario = null
    }

    fun limpiarError() {
        error = null
    }

    private fun validar(correo: String, clave: String): Boolean {
        error = when {
            !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Escribe un correo válido"
            clave.length < 6 -> "La contraseña debe tener mínimo 6 caracteres"
            else -> null
        }
        return error == null
    }

    private fun traducir(e: Exception?): String = when (e) {
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado"
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        is FirebaseNetworkException -> "Revisa tu conexión a internet"
        else -> "Ocurrió un error, inténtalo de nuevo"
    }
}