package com.example.mimusica

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ResultadoAdapter(private val resultados: List<Resultado>) :
    RecyclerView.Adapter<ResultadoAdapter.FilaViewHolder>()
{
    class FilaViewHolder(view: View): RecyclerView.ViewHolder(view)
    {
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloResultadoItem)
        val txtArtista: TextView = view.findViewById(R.id.txtArtistaResultadoItem)
        val btnGuardar: Button = view.findViewById(R.id.btnGuardarResultadoItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_resultado,parent, false)
        return FilaViewHolder(view)
    }

    override fun getItemCount(): Int {
        return resultados.size
    }

    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) {
        val resultado=resultados[position]
        holder.txtTitulo.text = resultado.titulo
        holder.txtArtista.text = "${resultado.artista} · ${resultado.genero}"

        holder.btnGuardar.setOnClickListener{
            val contexto = holder.itemView.context
            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            val datos = hashMapOf(
                "titulo" to resultado.titulo,
                "artista" to resultado.artista,
                "genero" to resultado.genero
            )
            val db = FirebaseFirestore.getInstance()
            db.collection("usuarios").document(uid).collection("canciones")
                .document(resultado.trackId.toString())
                .set(datos, SetOptions.merge())
                .addOnCompleteListener {entregado->
                    if(entregado.isSuccessful)
                    {
                        Toast.makeText(contexto, "Guardada: ${resultado.titulo}", Toast.LENGTH_SHORT).show()
                    }else
                    {
                        Toast.makeText(contexto, "No se pudo guardar: ${entregado.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }


        }
    }

}