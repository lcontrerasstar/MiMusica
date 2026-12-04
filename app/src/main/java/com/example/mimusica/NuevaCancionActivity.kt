// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de EditText para leer título y artista ingresados
import android.widget.EditText
// Importación de Spinner para leer el género musical seleccionado
import android.widget.Spinner
// Importación de Toast para mostrar notificaciones breves al usuario
import android.widget.Toast
// Importación para habilitar diseño de borde a borde (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros de barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat
// Importación de FirebaseAuth para obtener el UID del usuario autenticado
import com.google.firebase.auth.FirebaseAuth
// Importación de FirebaseFirestore para guardar la canción en la base de datos
import com.google.firebase.firestore.FirebaseFirestore

// Actividad que permite registrar una nueva canción en Firestore
class NuevaCancionActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_nueva_cancion a esta actividad
        setContentView(R.layout.activity_nueva_cancion)
        // Configura un listener para ajustar el padding según las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Obtiene las dimensiones de las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Aplica el padding correspondiente a la vista principal
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Devuelve los insets procesados
            insets
        }
    }

    // Se ejecuta al pulsar el botón Guardar
    fun btnGuardarOnClick(view: View) {
        //region Variables
        // Obtiene la referencia al campo de texto del título
        val edtTitulo = findViewById<EditText>(R.id.edtTituloNueva)
        // Obtiene la referencia al campo de texto del artista
        val edtArtista = findViewById<EditText>(R.id.edtArtistaNueva)
        // Obtiene la referencia al Spinner de género musical
        val spnGenero = findViewById<Spinner>(R.id.spnGeneroNueva)
        // Lee el título ingresado y elimina espacios sobrantes
        val titulo = edtTitulo.text.toString().trim()
        // Lee el artista ingresado y elimina espacios sobrantes
        val artista = edtArtista.text.toString().trim()
        // Obtiene el género seleccionado en el Spinner como texto
        val genero = spnGenero.selectedItem.toString()
        //endRegion

        // Verifica que el título no esté vacío
        if (titulo.isEmpty()) {
            // Muestra un error sobre el campo de título
            edtTitulo.error = "Escribe el título"
            // Enfoca el campo de título
            edtTitulo.requestFocus()
            // Detiene la ejecución si falta el título
            return
        }
        // Verifica que el artista no esté vacío
        if (artista.isEmpty()) {
            // Muestra un error sobre el campo de artista
            edtArtista.error = "Escribe el artista"
            // Enfoca el campo de artista
            edtArtista.requestFocus()
            // Detiene la ejecución si falta el artista
            return
        }

        // Obtiene el UID del usuario autenticado actualmente
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        // Crea un mapa con los campos del documento que se guardará en Firestore
        val datos = hashMapOf(
            // Guarda el título de la canción
            "titulo" to titulo,
            // Guarda el nombre del artista
            "artista" to artista,
            // Guarda el género seleccionado
            "genero" to genero,
            // Inicializa el contador de reproducciones en 0
            "veces" to 0
        )

        // Obtiene la instancia de FirebaseFirestore
        val db = FirebaseFirestore.getInstance()
        // Accede a la subcolección "canciones" del usuario actual
        db.collection("usuarios").document(uid).collection("canciones")
            // Agrega el nuevo documento con un ID automático
            .add(datos)
            // Escucha el resultado cuando finaliza la operación de guardado
            .addOnCompleteListener(this) { entregado ->
                // Verifica si la canción se guardó correctamente
                if (entregado.isSuccessful) {
                    // Muestra un mensaje de confirmación
                    Toast.makeText(this, "Canción guardada", Toast.LENGTH_SHORT).show()
                    // Cierra la pantalla y vuelve a la lista
                    finish()
                } else {
                    // Muestra el mensaje de error devuelto por Firestore
                    Toast.makeText(this, "Error: ${entregado.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Se ejecuta al pulsar el botón Cancelar
    fun btnCancelarOnClick(view: View) {
        // Cierra la pantalla sin guardar cambios
        finish()
    }
}