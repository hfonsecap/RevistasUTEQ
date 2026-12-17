package ec.edu.uteq.revistas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import org.json.JSONArray

data class Enlace(val titulo: String, val fecha: String, val url: String, val imagen: String)

/** Noticias y Videos UTEQ: lee la lista desde assets (noticias.json o videos.json). */
class EnlacesFragment : Fragment(R.layout.fragment_lista) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val archivo = requireArguments().getString("archivo").orEmpty()
        val arr = JSONArray(
            requireContext().assets.open(archivo).bufferedReader().use { it.readText() }
        )
        val datos = List(arr.length()) { i ->
            val j = arr.getJSONObject(i)
            Enlace(
                j.optString("titulo"), j.optString("fecha"),
                j.optString("url"), j.optString("imagen")
            )
        }
        view.findViewById<TextView>(R.id.estado).text = "Tocar para abrir"
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = EnlaceAdapter(datos)
        }
    }
}

class EnlaceAdapter(private val datos: List<Enlace>) :
    RecyclerView.Adapter<EnlaceAdapter.Holder>() {
    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val imagen: ImageView = v.findViewById(R.id.imagen)
        val titulo: TextView = v.findViewById(R.id.titulo)
        val fecha: TextView = v.findViewById(R.id.fecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_enlace, parent, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val x = datos[position]
        holder.titulo.text = x.titulo
        holder.fecha.text = x.fecha
        Glide.with(holder.imagen).load(x.imagen)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery).into(holder.imagen)
        holder.itemView.setOnClickListener { it.context.abrirEnlace(x.url) }
    }
}
