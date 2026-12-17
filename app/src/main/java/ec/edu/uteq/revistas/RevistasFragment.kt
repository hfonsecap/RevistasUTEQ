package ec.edu.uteq.revistas

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Lista de revistas. Al tocar una se abre IssuesActivity con sus ediciones. */
class RevistasFragment : Fragment(R.layout.fragment_lista) {
    private val datos = mutableListOf<Revista>()
    private val adaptador = RevistaAdapter(datos)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = adaptador
        }
        val estado = view.findViewById<TextView>(R.id.estado)
        estado.setOnClickListener { cargar(estado) }
        cargar(estado)
    }

    private fun cargar(estado: TextView) {
        val contexto = requireContext()
        estado.text = "Cargando revistas…"
        Api.cancelar(contexto, this)
        Api.get(contexto, this, "journals.php", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Revista.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin revistas · Tocar para actualizar"
            else "${datos.size} revistas · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }

    override fun onDestroyView() {
        Api.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
