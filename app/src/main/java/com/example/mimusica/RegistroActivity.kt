// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de Patterns para validar el formato de correo electrónico
import android.util.Patterns
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de CheckBox para verificar si aceptó los términos y condiciones
import android.widget.CheckBox
// Importación de EditText para leer los campos de texto del formulario
import android.widget.EditText
// Importación de RadioButton para leer la opción seleccionada del género
import android.widget.RadioButton
// Importación de RadioGroup para obtener qué RadioButton está marcado
import android.widget.RadioGroup
// Importación de Toast para mostrar mensajes breves en pantalla
import android.widget.Toast
// Importación para habilitar diseño de borde a borde (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros de barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat
// Importación de FirebaseAuth para registrar cuentas nuevas en Firebase
import com.google.firebase.auth.FirebaseAuth
// Importación de FirebaseAuthUserCollisionException para detectar si el correo ya existe
import com.google.firebase.auth.FirebaseAuthUserCollisionException

// Actividad para registrar una nueva cuenta de usuario
class RegistroActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_registro a esta actividad
        setContentView(R.layout.activity_registro)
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

    // Se ejecuta al pulsar el enlace para volver a la pantalla de inicio de sesión
    fun txtIrLoginOnClick(view: View) {
        // Cierra RegistroActivity y regresa a MainActivity
        finish()
    }

    // Se ejecuta al pulsar el botón Crear cuenta
    fun btnCrearCuentaOnClick(view: View) {
        //region Variables
        // Obtiene la referencia al campo del nombre
        val edtNombre = findViewById<EditText>(R.id.edtNombreRegistro)
        // Obtiene la referencia al campo del correo electrónico
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro)
        // Obtiene la referencia al campo de la contraseña
        val edtClave = findViewById<EditText>(R.id.edtClaveRegistro)
        // Obtiene la referencia al campo para repetir la contraseña
        val edtRepetirClave = findViewById<EditText>(R.id.edtRepetirClaveRegistro)
        // Obtiene la referencia al grupo de botones de género favorito
        val rgGenero = findViewById<RadioGroup>(R.id.rgGeneroRegistro)
        // Obtiene la referencia al CheckBox de términos y condiciones
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminosRegistro)
        // Busca el RadioButton que está seleccionado dentro del RadioGroup
        val rbElegido = findViewById<RadioButton>(rgGenero.checkedRadioButtonId)

        // Lee el nombre ingresado sin espacios al inicio o final
        val nombre = edtNombre.text.toString().trim()
        // Lee el correo ingresado sin espacios al inicio o final
        val correo = edtCorreo.text.toString().trim()
        // Lee la contraseña ingresada
        val clave = edtClave.text.toString()
        // Lee la confirmación de contraseña
        val repetirClave = edtRepetirClave.text.toString()
        // Obtiene el texto del género musical elegido
        val genero = rbElegido.text.toString()
        //endregion

        //region validadores Locales
        // Verifica que el nombre no esté vacío
        if (nombre.isEmpty()) {
            // Muestra un error en el campo de nombre
            edtNombre.error = "Escribe tu nombre"
            // Enfoca el campo de nombre
            edtNombre.requestFocus()
            // Detiene la ejecución si falta el nombre
            return
        }
        // Verifica que el correo tenga formato válido
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            // Muestra un error en el campo de correo
            edtCorreo.error = "El correo no es válido"
            // Enfoca el campo de correo
            edtCorreo.requestFocus()
            // Detiene la ejecución si el correo no es válido
            return
        }
        // Verifica que la contraseña tenga al menos 6 caracteres
        if (clave.length < 6) {
            // Muestra un error indicando la longitud mínima
            edtClave.error = "Mínimo 6 caracteres"
            // Enfoca el campo de contraseña
            edtClave.requestFocus()
            // Detiene la ejecución si la clave es muy corta
            return
        }

        // Verifica que ambas contraseñas coincidan
        if (clave != repetirClave) {
            // Muestra un error en el campo de repetir contraseña
            edtRepetirClave.error = "Las contraseñas no coinciden"
            // Enfoca el campo de repetir contraseña
            edtRepetirClave.requestFocus()
            // Detiene la ejecución si no coinciden
            return
        }
        // Verifica si el usuario marcó la casilla de términos y condiciones
        if (!chkTerminos.isChecked) {
            // Muestra un mensaje pidiendo aceptar los términos
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_LONG).show()
            // Detiene la ejecución si no aceptó los términos
            return
        }
        //endregion localew

        // Obtiene la instancia de FirebaseAuth
        val auth = FirebaseAuth.getInstance()
        // Crea una nueva cuenta en Firebase Auth con el correo y contraseña
        auth.createUserWithEmailAndPassword(correo, clave)
            // Escucha el resultado cuando finaliza el registro
            .addOnCompleteListener(this) { entregado ->
                // Verifica si la cuenta fue creada con éxito
                if (entregado.isSuccessful) {
                    // Muestra un mensaje de bienvenida con el nombre y género elegido
                    Toast.makeText(
                        this,
                        "Cuenta creada, $nombre. Te gusta: $genero",
                        Toast.LENGTH_LONG
                    ).show()
                    // Cierra la sesión automática para que el usuario inicie sesión desde el login
                    auth.signOut()
                    // Cierra la pantalla de registro y regresa al login
                    finish()
                } else if (entregado.exception is FirebaseAuthUserCollisionException) {
                    // Si el correo ya estaba registrado, muestra un error específico en el campo correo
                    edtCorreo.error = "Este correo ya tiene una cuenta"
                    // Enfoca el campo de correo
                    edtCorreo.requestFocus()
                } else {
                    // Muestra cualquier otro error devuelto por Firebase
                    Toast.makeText(this, "No se pudo crear la cuenta: ${entregado.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}
