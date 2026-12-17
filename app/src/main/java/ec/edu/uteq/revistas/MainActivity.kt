package ec.edu.uteq.revistas

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val barraClara = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(barraClara, barraClara)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val drawer = findViewById<DrawerLayout>(R.id.drawer_layout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = host.navController

        // Solo Inicio muestra ☰. Todos los demás apartados muestran la flecha ← para regresar.
        val config = AppBarConfiguration(setOf(R.id.homeFragment), drawer)
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(navView, navController)

        toolbar.inflateMenu(R.menu.toolbar_menu)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_menu -> {
                    drawer.openDrawer(GravityCompat.START)
                    true
                }
                R.id.action_info -> {
                    Toast.makeText(
                        this, "Howard Fonseca · Aplicaciones Móviles", Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                else -> false
            }
        }
        // Fuera de Inicio, el menú lateral se abre con el icono ☰ de la derecha.
        navController.addOnDestinationChangedListener { _, destino, _ ->
            toolbar.menu.findItem(R.id.action_menu).isVisible = destino.id != R.id.homeFragment
        }

        // Atrás: si el menú lateral está abierto, primero se cierra.
        val cerrarMenu = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = drawer.closeDrawer(GravityCompat.START)
        }
        onBackPressedDispatcher.addCallback(this, cerrarMenu)
        val barras = WindowCompat.getInsetsController(window, window.decorView)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                cerrarMenu.isEnabled = slideOffset > 0f
                // Iconos blancos sobre la cabecera verde, oscuros sobre la barra clara
                barras.isAppearanceLightStatusBars = slideOffset < 0.5f
            }

            override fun onDrawerClosed(drawerView: View) {
                cerrarMenu.isEnabled = false
            }
        })
        drawer.post {
            val abierto = drawer.isDrawerVisible(GravityCompat.START)
            cerrarMenu.isEnabled = abierto
            barras.isAppearanceLightStatusBars = !abierto
        }

        // Evita que las barras del sistema tapen el contenido.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_content)) { v, insets ->
            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }
    }
}
