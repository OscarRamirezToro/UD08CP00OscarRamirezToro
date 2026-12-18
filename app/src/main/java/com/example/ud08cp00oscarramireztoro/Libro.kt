package com.example.ud08cp00oscarramireztoro

import java.io.Serializable

data class Libro(
    val id: Int,
    var titulo: String,
    val autor: String,
    val anio: Int,
    val genero: String,
    val isbn: String,
    val sinopsis: String,
    val portadaRes: String // Nombre exacto del archivo en res/drawable sin extensión
) : Serializable
