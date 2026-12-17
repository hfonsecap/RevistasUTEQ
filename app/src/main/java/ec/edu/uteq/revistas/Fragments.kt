package ec.edu.uteq.revistas

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home)

class ProductosFragment : Fragment(R.layout.fragment_productos)

/** YouTube, Facebook y TikTok. El icono, el nombre y el enlace vienen de nav_graph.xml. */
class RedSocialFragment : Fragment(R.layout.fragment_red_social) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val red = requireArguments().getString("red").orEmpty()
        val url = requireArguments().getString("url").orEmpty()
        view.findViewById<ImageView>(R.id.icono)
            .setImageResource(requireArguments().getInt("icono"))
        view.findViewById<TextView>(R.id.texto).text = "Página oficial de la UTEQ en $red"
        view.findViewById<Button>(R.id.btn_abrir).apply {
            text = "Abrir $red"
            setOnClickListener { requireContext().abrirEnlace(url) }
        }
    }
}

/** Abre el enlace en la app instalada o en el navegador. */
fun Context.abrirEnlace(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "No hay una aplicación para abrir el enlace", Toast.LENGTH_SHORT).show()
    }
}
