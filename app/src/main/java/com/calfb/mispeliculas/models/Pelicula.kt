package com.calfb.mispeliculas.models

import com.google.firebase.firestore.DocumentId

data class Pelicula(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val director: String = "",
    val genero: String = "",
    val anio: Int = 0,
    val calificacion: Int = 0,
    val userId: String = "",
    val createdAt: Long = 0L
)