package com.calfb.mispeliculas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.calfb.mispeliculas.models.Pelicula
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class PeliculaViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val coleccion = FirebaseFirestore.getInstance().collection("peliculas")
    private var escucha: ListenerRegistration? = null

    var peliculas by mutableStateOf(listOf<Pelicula>())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Leer: solo las películas del usuario, en tiempo real
    fun escuchar() {
        val uid = auth.currentUser?.uid ?: return
        escucha?.remove()
        cargando = true
        escucha = coleccion.whereEqualTo("userId", uid)
            .addSnapshotListener { datos, e ->
                cargando = false
                if (e != null) {
                    error = "No se pudieron cargar las películas"
                } else if (datos != null) {
                    error = null
                    peliculas = datos.toObjects(Pelicula::class.java)
                        .sortedByDescending { it.createdAt }
                }
            }
    }

    fun detener() {
        escucha?.remove()
        escucha = null
        peliculas = emptyList()
        error = null
    }

    // Crear y actualizar
    fun guardar(pelicula: Pelicula) {
        val uid = auth.currentUser?.uid ?: return
        error = null
        val tarea = if (pelicula.id.isEmpty()) {
            coleccion.add(pelicula.copy(userId = uid, createdAt = System.currentTimeMillis()))
        } else {
            coleccion.document(pelicula.id).set(pelicula, SetOptions.merge())
        }
        tarea.addOnFailureListener { error = "No se pudo guardar la película" }
    }

    // Eliminar
    fun eliminar(id: String) {
        error = null
        coleccion.document(id).delete()
            .addOnFailureListener { error = "No se pudo eliminar la película" }
    }

    override fun onCleared() {
        escucha?.remove()
    }
}