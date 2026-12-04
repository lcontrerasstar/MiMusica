// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Intent para navegar hacia otras pantallas
import android.content.Intent
// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de Patterns para validar el formato de correo electrónico
import android.util.Patterns
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de EditText para leer correo y contraseña
import android.widget.EditText
// Importación de Toast para mostrar mensajes breves al usuario
import android.widget.Toast
// Importación para habilitar diseño de borde a borde (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros de barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat
// Importación de FirebaseAuth para autenticar al usuario con correo y contraseña
import com.google.firebase.auth.FirebaseAuth

// Actividad principal (pantalla de inicio de sesión)
class MainActivity : AppCompatActivity() {
    // Método que se ejecuta al iniciar la actividad por primera vez
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_main a esta actividad
        setContentView(R.layout.activity_main)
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

    // Se ejecuta al pulsar el botón Ingresar
    fun IngresarOnClick(view: View) {
        //region Variables
        // Obtiene la referencia al campo de correo electrónico
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoLogin)
        // Obtiene la referencia al campo de contraseña
        val edtClave = findViewById<EditText>(R.id.edtClaveLogin)
        // Lee el texto ingresado en el campo de correo
        val correo = edtCorreo.text.toString()
        // Lee el texto ingresado en el campo de contraseña
        val clave = edtClave.text.toString()
        //endregion

        //region validaciones locales
        // Verifica si el correo está vacío
        if (correo.isEmpty()) {
            // Muestra un error en el campo de correo
            edtCorreo.error = "Debes ingresar un correo"
            // Enfoca el campo de correo
            edtCorreo.requestFocus()
            // Detiene el flujo si hay error
            return
        }
        // Verifica si el texto cumple con el patrón estándar de un correo electrónico
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            // Muestra un error indicando correo inválido
            edtCorreo.error = "El correo no es válido"
            // Enfoca el campo de correo
            edtCorreo.requestFocus()
            // Detiene el flujo si hay error
            return
        }
        // Verifica que la contraseña tenga al menos 6 caracteres
        if (clave.length < 6) {
            // Muestra un error indicando la longitud mínima
            edtClave.error = "La clave debe ser de mínimo 6 caracteres"
            // Enfoca el campo de contraseña
            edtClave.requestFocus()
            // Detiene el flujo si hay error
            return
        }
        //endregion

        // Obtiene la instancia de FirebaseAuth
        val auth = FirebaseAuth.getInstance()
        // Intenta iniciar sesión en Firebase con el correo y la contraseña ingresados
        auth.signInWithEmailAndPassword(correo, clave)
            // Escucha el resultado cuando finaliza la autenticación
            .addOnCompleteListener(this) { entregado ->
                // Verifica si el inicio de sesión fue exitoso
                if (entregado.isSuccessful) {
                    // Muestra un saludo breve con el correo del usuario
                    Toast.makeText(this, "Hola, $correo", Toast.LENGTH_SHORT).show()
                    // Crea un Intent para abrir la pantalla ListaActivity
                    val intent = Intent(this, ListaActivity::class.java)
                    // Inicia ListaActivity
                    startActivity(intent)
                    // Cierra MainActivity para que no vuelva al login al presionar Atrás
                    finish()
                } else {
                    // Muestra un mensaje indicando que las credenciales son incorrectas
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_LONG).show()
                }
            }
    }

    // Se ejecuta al tocar el texto/enlace para ir al registro
    fun txtRegistroOnclick(view: View) {
        // Crea un Intent para abrir RegistroActivity
        val intent = Intent(this, RegistroActivity::class.java)
        // Inicia la pantalla de registro de usuario
        startActivity(intent)
    }
}