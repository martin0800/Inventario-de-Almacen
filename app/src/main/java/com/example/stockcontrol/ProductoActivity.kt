package com.example.stockcontrol

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProductoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_producto)

        val nombre = findViewById<EditText>(R.id.etNombreProducto)
        val spinner = findViewById<Spinner>(R.id.spOpcionesProducto)
        val btnBuscar = findViewById<Button>(R.id.btnBuscarProducto)
        val btnVolver = findViewById<Button>(R.id.btnVolverProducto)

        val opciones = arrayOf(
            "Selecciona una opción",
            "Buscar por nombre",
            "Consultar disponibilidad",
            "Consultar precio"
        )

        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            opciones
        )

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adaptador

        btnBuscar.setOnClickListener {

            val nombreProducto = nombre.text.toString().trim()
            val opcionSeleccionada = spinner.selectedItem.toString()

            if (nombreProducto.isEmpty()) {
                nombre.error = "Ingresa el nombre del producto"
                nombre.requestFocus()
                return@setOnClickListener
            }

            if (spinner.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Selecciona una opción",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            Toast.makeText(
                this,
                "Producto: $nombreProducto\nOpción: $opcionSeleccionada",
                Toast.LENGTH_LONG
            ).show()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}