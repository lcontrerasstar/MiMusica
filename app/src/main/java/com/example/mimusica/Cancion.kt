// Paquete principal de la aplicación
package com.example.mimusica

// Clase de datos que representa una canción almacenada en Firestore
data class Cancion(
    // Identificador único del documento en Firestore
    val id: String,
    // Título de la canción
    val titulo: String,
    // Nombre del artista o banda
    val artista: String,
    // Género musical de la canción
    val genero: String,
    // Cantidad de veces que se ha escuchado la canción (mutable)
    var veces: Int
)