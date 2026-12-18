package com.example.stockcontrol

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SalidaActivity : AppCompatActivity() {

    private lateinit var firestoreService: FirestoreService
    private val productos = mutableListOf<Producto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salida)

        firestoreService = FirestoreService()

        val spinner = findViewById<Spinner>(R.id.spProductoSalida)
        val cantidad = findViewById<EditText>(R.id.etCantidadSalida)
        val observacion = findViewById<EditText>(R.id.etObservacionSalida)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarSalida)
        val btnVolver = findViewById<Button>(R.id.btnVolverSalida)

        btnVolver.setOnClickListener {
            finish()
        }

        cargarProductos(spinner)

        btnGuardar.setOnClickListener {

            val posicion = spinner.selectedItemPosition
            val cantidadTexto = cantidad.text.toString().trim()
            val observacionTexto = observacion.text.toString().trim()

            if (posicion < 0 || posicion >= productos.size) {
                mensaje("Selecciona un producto")
                return@setOnClickListener
            }

            val cantidadValor = cantidadTexto.toIntOrNull()

            if (cantidadValor == null || cantidadValor <= 0) {
                cantidad.error = "Ingresa una cantidad válida"
                return@setOnClickListener
            }

            val producto = productos[posicion]

            btnGuardar.isEnabled = false

            firestoreService.registrarSalida(
                codigo = producto.codigo,
                cantidadSalida = cantidadValor,
                observacion = observacionTexto,

                onSuccess = {
                    btnGuardar.isEnabled = true
                    cantidad.text.clear()
                    observacion.text.clear()

                    mensaje("Salida registrada correctamente")
                    cargarProductos(spinner)
                },

                onError = { error ->
                    btnGuardar.isEnabled = true
                    mensaje(error)
                }
            )
        }
    }

    private fun cargarProductos(spinner: Spinner) {

        firestoreService.obtenerProductos(
            onSuccess = { lista ->

                productos.clear()
                productos.addAll(lista)

                val nombres = productos.map { it.nombre }

                val adaptador = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    nombres
                )

                adaptador.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )

                spinner.adapter = adaptador
            },

            onError = { error ->
                mensaje(error)
            }
        )
    }

    private fun mensaje(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
    }
}