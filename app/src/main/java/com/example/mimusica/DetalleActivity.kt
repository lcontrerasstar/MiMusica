// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de TextView para mostrar los detalles de la canción
import android.widget.TextView
// Importación de Toast para mostrar notificaciones breves
import android.widget.Toast
// Importación para habilitar diseño de borde a borde (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros de barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Actividad que muestra el detalle completo de una canción seleccionada
class DetalleActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_detalle a esta actividad
        setContentView(R.layout.activity_detalle)
        // Configura un listener para ajustar el padding según las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Obtiene las dimensiones de las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Aplica el padding correspondiente a la vista principal
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Devuelve los insets procesados
            insets
        }

        // Recupera el título de la canción enviado desde el Intent
        val cancion = intent.getStringExtra("cancion")
        // Recupera el artista enviado desde el Intent
        val artista = intent.getStringExtra("artista")
        // Recupera el género enviado desde el Intent
        val genero = intent.getStringExtra("genero")
        // Recupera el número de reproducciones (0 por defecto si no viene)
        val veces = intent.getIntExtra("veces", 0)

        // Obtiene la referencia al TextView del título
        val txtCancion = findViewById<TextView>(R.id.txtCancionDetalle)
        // Obtiene la referencia al TextView del artista
        val txtArtista = findViewById<TextView>(R.id.txtArtistaDetalle)
        // Obtiene la referencia al TextView del género
        val txtGenero = findViewById<TextView>(R.id.txtGeneroDetalle)
        // Obtiene la referencia al TextView del contador de veces
        val txtVeces = findViewById<TextView>(R.id.txtVecesDetalle)

        // Muestra el título en pantalla
        txtCancion.text = cancion
        // Muestra el artista en pantalla
        txtArtista.text = artista
        // Muestra el género en pantalla
        txtGenero.text = genero
        // Muestra el texto formateado con la cantidad de veces escuchada
        txtVeces.text = "Escuchada $veces veces"
    }

    // Se ejecuta al pulsar el botón Eliminar
    fun btnEliminarOnClick(view: View) {
        val id = intent.getStringExtra("id")!!
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("canciones")
            .document(id)
            .delete()
            .addOnCompleteListener (this) {entregado->
                if(entregado.isSuccessful)
                {
                    // Muestra un mensaje confirmando la eliminación
                    Toast.makeText(this, "Canción eliminada con éxito", Toast.LENGTH_LONG).show()
                    // Cierra la pantalla actual y vuelve a la lista
                    finish()
                }else
                {
                    Toast.makeText(this, "No se pudo eliminar: ${entregado.exception?.message}", Toast.LENGTH_LONG).show()
                }

            }

    }

    // Se ejecuta al pulsar el botón Volver
    fun btnVolverOnClick(view: View) {
        // Cierra la pantalla actual y vuelve atrás
        finish()
    }
}