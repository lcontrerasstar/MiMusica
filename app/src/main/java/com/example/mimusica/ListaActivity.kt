// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Intent para navegar entre pantallas (Activities)
import android.content.Intent
// Importación de Bundle para recibir el estado guardado de la actividad
import android.os.Bundle
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de Toast para mostrar mensajes cortos en pantalla
import android.widget.Toast
// Importación para habilitar el diseño de pantalla completa (edge-to-edge)
import androidx.activity.enableEdgeToEdge
// Importación de AppCompatActivity, clase base de la pantalla
import androidx.appcompat.app.AppCompatActivity
// Importación de ViewCompat para aplicar márgenes seguros respecto a barras del sistema
import androidx.core.view.ViewCompat
// Importación de WindowInsetsCompat para obtener el tamaño de las barras del sistema
import androidx.core.view.WindowInsetsCompat
// Importación de LinearLayoutManager para mostrar la lista en formato vertical
import androidx.recyclerview.widget.LinearLayoutManager
// Importación de RecyclerView para listar las canciones de forma eficiente
import androidx.recyclerview.widget.RecyclerView
// Importación de FirebaseAuth para obtener el usuario autenticado actual
import com.google.firebase.auth.FirebaseAuth
// Importación de FirebaseFirestore para consultar la base de datos en la nube
import com.google.firebase.firestore.FirebaseFirestore

// Actividad que muestra la lista de canciones del usuario
class ListaActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla por primera vez
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita que el contenido se dibuje detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_lista a esta actividad
        setContentView(R.layout.activity_lista)
        // Configura un listener para ajustar el padding según las barras del sistema (status bar / navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Obtiene las dimensiones de las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Aplica ese espacio como padding en la vista principal
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Devuelve los insets procesados
            insets
        }

        // Busca el RecyclerView en el diseño por su ID
        val rvCanciones = findViewById<RecyclerView>(R.id.rvCancionesLista)
        // Asigna un LinearLayoutManager para organizar los elementos en una lista vertical
        rvCanciones.layoutManager = LinearLayoutManager(this)
    }

    // Método que se ejecuta cada vez que la pantalla vuelve a estar visible para el usuario
    override fun onResume() {
        // Llama a la implementación de la clase padre
        super.onResume()
        // Recarga la lista de canciones desde Firestore para reflejar cambios recientes
        cargarCanciones()
    }

    // Consulta en Firestore las canciones del usuario actual y las muestra en el RecyclerView
    fun cargarCanciones() {
        // Obtiene el UID del usuario autenticado actualmente en Firebase Auth
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        // Obtiene la instancia de la base de datos Firebase Firestore
        val db = FirebaseFirestore.getInstance()
        // Accede a la subcolección "canciones" dentro del documento del usuario
        db.collection("usuarios").document(uid).collection("canciones")
            // Ordena los resultados alfabéticamente por el campo "titulo"
            .orderBy("titulo")
            // Ejecuta la consulta de lectura una sola vez
            .get()
            // Escucha el resultado cuando la consulta termina
            .addOnCompleteListener(this) { entregado ->
                // Verifica si la consulta fue exitosa
                if (entregado.isSuccessful) {
                    // Crea una lista mutable vacía para ir guardando las canciones obtenidas
                    val canciones = mutableListOf<Cancion>()
                    // Recorre cada documento devuelto por Firestore
                    for (documento in entregado.result) {
                        // Construye un objeto Cancion con los datos del documento
                        val cancion = Cancion(
                            // ID único del documento en Firestore
                            documento.id,
                            // Lee el título o usa cadena vacía si es nulo
                            documento.getString("titulo") ?: "",
                            // Lee el artista o usa cadena vacía si es nulo
                            documento.getString("artista") ?: "",
                            // Lee el género o usa cadena vacía si es nulo
                            documento.getString("genero") ?: "",
                            // Lee el contador de veces como Long (0 por defecto) y lo convierte a Int
                            (documento.getLong("veces") ?: 0L).toInt()
                        )
                        // Agrega la canción construida a la lista
                        canciones.add(cancion)
                    }
                    // Busca el RecyclerView en el layout
                    val rvCanciones = findViewById<RecyclerView>(R.id.rvCancionesLista)
                    // Asigna un nuevo CancionAdapter con la lista obtenida para mostrarla en pantalla
                    rvCanciones.adapter = CancionAdapter(canciones)
                } else {
                    // Muestra un mensaje de error si falló la lectura desde Firestore
                    Toast.makeText(this, "No se pudo leer: ${entregado.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    // Se ejecuta al pulsar el botón para agregar/buscar una canción
    fun btnAgregarOnclick(view: View) {
        // Crea un Intent para abrir BuscarActivity
        val intent = Intent(this, BuscarActivity::class.java)
        // Inicia la pantalla de búsqueda
        startActivity(intent)
    }

    // Se ejecuta al pulsar el botón de IA
    fun btnIAOnClick(view: View) {
        // Crea un Intent para abrir IAActivity
        val intent = Intent(this, IAActivity::class.java)
        // Inicia la pantalla de recomendaciones con IA
        startActivity(intent)
    }

    // Se ejecuta al pulsar el botón Salir
    fun btnSalirOnClick(view: View) {
        // Cierra la actividad actual y vuelve atrás
        finish()
    }
}