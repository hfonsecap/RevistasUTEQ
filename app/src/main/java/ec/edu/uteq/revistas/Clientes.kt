package ec.edu.uteq.revistas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class Cliente(
    val id: Int, val nombre: String, val ciudad: String,
    val telefono: String, val correo: String
)

/** Datos de ejemplo para la práctica. No son personas reales. */
val CLIENTES = listOf(
    Cliente(1, "Ana Torres", "Quevedo", "0990000001", "ana@example.com"),
    Cliente(2, "Carlos Vera", "Buena Fe", "0990000002", "carlos@example.com"),
    Cliente(3, "Daniela Mora", "Valencia", "0990000003", "daniela@example.com"),
    Cliente(4, "Esteban Ruiz", "Mocache", "0990000004", "esteban@example.com"),
    Cliente(5, "Gabriela León", "Ventanas", "0990000005", "gabriela@example.com"),
    Cliente(6, "Jorge Cedeño", "El Empalme", "0990000006", "jorge@example.com"),
    Cliente(7, "María Salazar", "Babahoyo", "0990000007", "maria@example.com"),
    Cliente(8, "Pedro Zambrano", "La Maná", "0990000008", "pedro@example.com")
)

/** Apartado Clientes. La flecha ← regresa a Inicio. */
class ClientesFragment : Fragment(R.layout.fragment_clientes) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.btn_lista).setOnClickListener {
            findNavController().navigate(R.id.action_clientes_to_lista)
        }
    }
}

/** Lista de clientes. La Toolbar muestra la flecha ← para regresar a Clientes. */
class ListaClientesFragment : Fragment(R.layout.fragment_lista) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.estado).text = "${CLIENTES.size} clientes"
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ClienteAdapter(CLIENTES) { cliente ->
                val nav = findNavController()
                // Evita un error si se tocan dos clientes a la vez
                if (nav.currentDestination?.id == R.id.listaClientesFragment)
                    nav.navigate(
                        R.id.action_lista_to_detalle, bundleOf("cliente_id" to cliente.id)
                    )
            }
        }
    }
}

/** Datos de un cliente. La flecha ← regresa a la lista. */
class DetalleFragment : Fragment(R.layout.fragment_detalle) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val id = requireArguments().getInt("cliente_id")
        val c = CLIENTES.firstOrNull { it.id == id } ?: return
        view.findViewById<TextView>(R.id.detalle_nombre).text = c.nombre
        view.findViewById<TextView>(R.id.detalle_datos).text =
            "Ciudad: ${c.ciudad}\nTeléfono: ${c.telefono}\nCorreo: ${c.correo}"
    }
}

class ClienteAdapter(
    private val datos: List<Cliente>, private val alTocar: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.Holder>() {
    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val nombre: TextView = v.findViewById(R.id.nombre)
        val ciudad: TextView = v.findViewById(R.id.ciudad)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val c = datos[position]
        holder.nombre.text = c.nombre
        holder.ciudad.text = c.ciudad
        holder.itemView.setOnClickListener { alTocar(c) }
    }
}
