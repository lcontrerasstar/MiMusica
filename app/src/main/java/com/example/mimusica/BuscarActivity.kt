// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Intent para navegar hacia otras pantallas
import android.content.Intent
// Importación de Bundle para recibir el estado de la actividad
import android.os.Bundle
// Importación de View para manejar eventos de clic desde el layout XML
import android.view.View
// Importación de EditText para leer el texto de búsqueda ingresado
import android.widget.EditText
// Importación de Spinner para seleccionar el tipo de búsqueda
import android.widget.Spinner
import android.widget.TextView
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder

// Actividad que permite buscar canciones o ir a agregar una nueva manualmente
class BuscarActivity : AppCompatActivity() {
    // Método que se ejecuta al crear la pantalla por primera vez
    override fun onCreate(savedInstanceState: Bundle?) {
        // Llama a la implementación de la clase padre
        super.onCreate(savedInstanceState)
        // Habilita el modo pantalla completa detrás de las barras del sistema
        enableEdgeToEdge()
        // Asigna el diseño XML activity_buscar a esta actividad
        setContentView(R.layout.activity_buscar)
        // Configura un listener para ajustar el padding según las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Obtiene las dimensiones de las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Aplica el padding correspondiente a la vista principal
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Devuelve los insets procesados
            insets
        }

        val rvResultados = findViewById<RecyclerView>(R.id.rvResultadoBuscar)
        rvResultados.layoutManager= LinearLayoutManager(this)
    }

    // Se ejecuta al pulsar el botón Buscar
    fun btnBuscarOnClick(view: View) {
        // Obtiene la referencia al campo de texto de búsqueda
        val edtBusqueda = findViewById<EditText>(R.id.edtBusquedaBuscar)
        // Obtiene la referencia al selector (Spinner) de tipo de búsqueda
        val spnTipo = findViewById<Spinner>(R.id.spnTipoBusqueda)
        // Lee el texto ingresado y elimina espacios al inicio y final
        val busqueda = edtBusqueda.text.toString().trim()
        // Obtiene la opción seleccionada en el Spinner como texto
        val tipo = spnTipo.selectedItem.toString()

        // Verifica si el campo de búsqueda está vacío
        if (busqueda.isEmpty()) {
            // Muestra un mensaje de error sobre el campo de texto
            edtBusqueda.error = "Escribe qué quieres buscar"
            // Coloca el foco en el campo de búsqueda
            edtBusqueda.requestFocus()
            // Detiene la ejecución del método
            return
        }

        val atributo = if(tipo=="Por artista") "artistTerm" else "songTerm"
        val termino = URLEncoder.encode(busqueda,"UTF-8")
        val direccion = getString(R.string.itunes_busqueda,termino,atributo)

        Thread{
            try {
                val texto = URL(direccion).readText()
                val resultados=leerResultados(texto)
                runOnUiThread{
                    mostrarResultados(resultados)
                }
            }catch (e: Exception){
                runOnUiThread {
                    Toast.makeText(this, "No se pudo buscar: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()


    }

    // Se ejecuta al pulsar el botón para agregar una nueva canción manualmente
    fun btnNuevaOnClick(view: View) {
        // Crea un Intent para abrir NuevaCancionActivity
        val intent = Intent(this, NuevaCancionActivity::class.java)
        // Inicia la pantalla para registrar una nueva canción
        startActivity(intent)
        // Cierra BuscarActivity para no dejarla en el historial al volver
        finish()
    }

    fun leerResultados(texto: String): List<Resultado>
    {
        val resultados= mutableListOf<Resultado>()
        val json = JSONObject(texto)
        val lista= json.getJSONArray("results")

        for (i in 0 until lista.length())
        {
            val item = lista.getJSONObject(i)
            val resultado= Resultado(
                item.getLong("trackId"),
                item.getString("trackName"),
                item.getString("artistName"),
                item.optString("primaryGenreName", "")
            )
            resultados.add(resultado)
        }
        return resultados
    }

    fun mostrarResultados(resultados:List<Resultado>)
    {
        val txtResultados= findViewById<TextView>(R.id.txtResultadosBuscar)
        val rvResultados= findViewById<RecyclerView>(R.id.rvResultadoBuscar)

        txtResultados.text = "Resultados (${resultados.size})"
        rvResultados.adapter = ResultadoAdapter(resultados)

        if(resultados.isEmpty())
        {
            Toast.makeText(this, "No hay canciones con ese nombre", Toast.LENGTH_SHORT).show()
        }
    }
}
