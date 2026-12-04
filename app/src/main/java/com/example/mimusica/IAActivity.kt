// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de EditText para leer el estado de ánimo ingresado por el usuario
import android.widget.EditText
// Importación de TextView para mostrar la respuesta generada
import android.widget.TextView
// Importación para habilitar diseño de borde a borde (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros de barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat

// Actividad que genera recomendaciones musicales según el estado de ánimo
class IAActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_ia a esta actividad
        setContentView(R.layout.activity_ia)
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

    // Se ejecuta al pulsar el botón Volver
    fun btnVolverOnClick(view: View) {
        // Cierra la actividad actual y regresa a la anterior
        finish()
    }

    // Se ejecuta al pulsar el botón Generar playlist
    fun btnGenerarOnClick(view: View) {
        // Obtiene la referencia al campo donde el usuario escribe su estado de ánimo
        val edtAnimo = findViewById<EditText>(R.id.edtAnimoIA)
        // Obtiene la referencia al TextView donde se mostrará la respuesta
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        // Lee el texto ingresado y elimina espacios al inicio y al final
        val animo = edtAnimo.text.toString().trim()

        // Verifica si el campo está vacío
        if (animo.isEmpty()) {
            // Muestra un mensaje de error en el campo de texto
            edtAnimo.error = "Coméntanos como te sientes"
            // Coloca el foco en el campo para que el usuario escriba
            edtAnimo.requestFocus()
            // Detiene la ejecución del método
            return
        }

        // Muestra un mensaje temporal indicando el estado de ánimo buscado
        txtRespuesta.text = "Buscando canciones para: $animo"
    }
}
