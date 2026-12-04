package com.example.stockcontrol

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var listaProductos: MutableList<Producto>
    private lateinit var adaptador: ProductoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        listaProductos = mutableListOf(
            Producto("P001", "Arroz", "Arroz 1 kg", 1500.0, 20, 5),
            Producto("P002", "Azúcar", "Azúcar 1 kg", 1200.0, 15, 5),
            Producto("P003", "Aceite", "Aceite 1 litro", 2500.0, 10, 3),
            Producto("P004", "Leche", "Leche 1 litro", 1100.0, 25, 5),
            Producto("P005", "Fideos", "Fideos 400 g", 900.0, 30, 5)
        )

        val recyclerView = findViewById<RecyclerView>(R.id.rvProductos)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adaptador = ProductoAdapter(listaProductos) { producto ->
            abrirDetalle(producto)
        }

        recyclerView.adapter = adaptador

        // Cambiar a modo claro
        findViewById<Button>(R.id.btnModoClaro).setOnClickListener {
            guardarTema("claro")
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Cambiar a modo oscuro
        findViewById<Button>(R.id.btnModoOscuro).setOnClickListener {
            guardarTema("oscuro")
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        // Abrir pantalla Agregar/Buscar
        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            val intent = Intent(this, ProductoActivity::class.java)
            startActivity(intent)
        }

        // Abrir pantalla IA
        findViewById<Button>(R.id.btnIA).setOnClickListener {
            val intent = Intent(this, IAActivity::class.java)
            startActivity(intent)
        }

        // Cerrar sesión
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            cerrarSesion()
        }
    }

    private fun guardarTema(tema: String) {
        val preferencias = getSharedPreferences(
            "StockControlPreferencias",
            MODE_PRIVATE
        )

        preferencias.edit()
            .putString("tema", tema)
            .apply()
    }

    private fun abrirDetalle(producto: Producto) {
        val intent = Intent(this, DetalleProductoActivity::class.java)

        intent.putExtra("codigo", producto.codigo)
        intent.putExtra("nombre", producto.nombre)
        intent.putExtra("descripcion", producto.descripcion)
        intent.putExtra("precio", producto.precio)
        intent.putExtra("cantidad", producto.stock)
        intent.putExtra("stockMinimo", producto.stockMinimo)

        startActivity(intent)
    }

    private fun cerrarSesion() {
        auth.signOut()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}