package com.example.stockcontrol

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestoreService: FirestoreService
    private lateinit var listaProductos: MutableList<Producto>
    private lateinit var adaptador: ProductoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestoreService = FirestoreService()

        listaProductos = mutableListOf()

        val recyclerView = findViewById<RecyclerView>(R.id.rvProductos)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adaptador = ProductoAdapter(
            listaProductos,
            { producto ->
                abrirDetalle(producto)
            },
            { producto, onSuccess, onError ->

                firestoreService.actualizarStock(
                    codigo = producto.codigo,
                    nuevoStock = producto.stock - 1,
                    onSuccess = onSuccess,
                    onError = onError
                )
            }
        )

        recyclerView.adapter = adaptador

        // Modo claro
        findViewById<Button>(R.id.btnModoClaro).setOnClickListener {
            guardarTema("claro")
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Modo oscuro
        findViewById<Button>(R.id.btnModoOscuro).setOnClickListener {
            guardarTema("oscuro")
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        // Agregar producto
        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            startActivity(Intent(this, ProductoActivity::class.java))
        }

        // Registrar entrada
        findViewById<Button>(R.id.btnEntrada).setOnClickListener {
            startActivity(Intent(this, EntradaActivity::class.java))
        }

        // Registrar salida
        findViewById<Button>(R.id.btnSalida).setOnClickListener {
            startActivity(Intent(this, SalidaActivity::class.java))
        }

        // Consultar historial
        findViewById<Button>(R.id.btnHistorial).setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }

        // Consultar alertas
        findViewById<Button>(R.id.btnAlertas).setOnClickListener {
            startActivity(Intent(this, AlertasActivity::class.java))
        }

        // Abrir asistente IA
        findViewById<Button>(R.id.btnIA).setOnClickListener {
            startActivity(Intent(this, IAActivity::class.java))
        }

        // Cerrar sesión
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            cerrarSesion()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adaptador.isInitialized) {
            cargarProductos()
        }
    }

    // Consultar productos en Firestore
    private fun cargarProductos() {

        firestoreService.obtenerProductos(
            onSuccess = { productos ->

                listaProductos.clear()
                listaProductos.addAll(productos)

                adaptador.notifyDataSetChanged()

                if (productos.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Todavía no tienes productos registrados",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },

            onError = { error ->

                Toast.makeText(
                    this,
                    "Error al consultar inventario: $error",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // Guardar preferencia del tema
    private fun guardarTema(tema: String) {

        val preferencias = getSharedPreferences(
            "StockControlPreferencias",
            MODE_PRIVATE
        )

        preferencias.edit()
            .putString("tema", tema)
            .apply()
    }

    // Abrir detalle del producto
    private fun abrirDetalle(producto: Producto) {

        val intent = Intent(this, DetalleProductoActivity::class.java)

        intent.putExtra("codigo", producto.codigo)
        intent.putExtra("nombre", producto.nombre)
        intent.putExtra("descripcion", producto.descripcion)
        intent.putExtra("precio", producto.precio)
        intent.putExtra("cantidad", producto.cantidad)
        intent.putExtra("stockMinimo", producto.stockMinimo)

        startActivity(intent)
    }

    // Cerrar sesión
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