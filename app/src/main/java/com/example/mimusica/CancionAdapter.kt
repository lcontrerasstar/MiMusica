// Paquete principal de la aplicación
package com.example.mimusica

// Importación de Intent para abrir la pantalla de detalle al tocar una fila
import android.content.Intent
// Importación de LayoutInflater para convertir el XML de la fila en una vista real
import android.view.LayoutInflater
// Importación de View para representar la vista de cada elemento
import android.view.View
// Importación de ViewGroup para referenciar el contenedor padre del RecyclerView
import android.view.ViewGroup
// Importación de Button para manejar el botón "+1" de cada fila
import android.widget.Button
// Importación de TextView para mostrar los textos de la canción
import android.widget.TextView
// Importación de RecyclerView para crear el adaptador y su ViewHolder
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Adaptador que conecta la lista de objetos Cancion con el RecyclerView
class CancionAdapter(private val canciones: List<Cancion>) :
    RecyclerView.Adapter<CancionAdapter.FilaViewHolder>() {

    // ViewHolder que guarda las referencias a los controles visuales de una fila
    class FilaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // TextView donde se muestra el título de la canción
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloFilaItem)
        // TextView donde se muestra el nombre del artista
        val txtArtista: TextView = view.findViewById(R.id.txtArtistaFilaItem)
        // TextView donde se muestra cuántas veces se ha escuchado
        val txtVeces: TextView = view.findViewById(R.id.txtVecesFilaItem)
        // Botón para incrementar el contador de reproducciones
        val btnMasUno: Button = view.findViewById(R.id.btnMasUnoFilaItem)
    }

    // Crea una nueva vista de fila inflando el layout item_cancion cuando el RecyclerView la necesita
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder {
        // Infla el diseño XML de una fila individual
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cancion, parent, false)
        // Devuelve el ViewHolder envolviendo la vista recién creada
        return FilaViewHolder(view)
    }

    // Indica al RecyclerView cuántos elementos tiene la lista en total
    override fun getItemCount(): Int {
        // Retorna el tamaño de la lista de canciones
        return canciones.size
    }

    // Asigna los datos de la canción correspondiente a la posición dada dentro del ViewHolder
    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) {
        // Obtiene el objeto Cancion en la posición actual
        val cancion = canciones[position]
        // Muestra el título de la canción en la fila
        holder.txtTitulo.text = cancion.titulo
        // Muestra el artista de la canción en la fila
        holder.txtArtista.text = cancion.artista
        // Muestra el contador de veces escuchada
        holder.txtVeces.text = "Escuchada ${cancion.veces} veces"

        // Configura la acción al pulsar el botón "+1"
        holder.btnMasUno.setOnClickListener {
            // Incrementa en 1 el contador de veces en memoria
            cancion.veces = cancion.veces + 1
            // Actualiza el texto mostrado en la fila con el nuevo valor
            holder.txtVeces.text = "Escuchada ${cancion.veces} veces"

            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            val db = FirebaseFirestore.getInstance()

            db.collection("usuarios").document(uid).collection("canciones")
                .document(cancion.id)
                .update("veces", cancion.veces)

        }

        // Configura la acción al tocar cualquier parte de la fila
        holder.itemView.setOnClickListener {
            // Obtiene el contexto desde la vista de la fila
            val contexto = holder.itemView.context
            // Crea un Intent para abrir DetalleActivity
            val intent = Intent(contexto, DetalleActivity::class.java)
            intent.putExtra("id",cancion.id)
            // Envía el título de la canción como extra
            intent.putExtra("cancion", cancion.titulo)
            // Envía el artista como extra
            intent.putExtra("artista", cancion.artista)
            // Envía el género como extra
            intent.putExtra("genero", cancion.genero)
            // Envía la cantidad de veces escuchada como extra
            intent.putExtra("veces", cancion.veces)
            // Inicia la pantalla de detalle
            contexto.startActivity(intent)
        }
    }
}