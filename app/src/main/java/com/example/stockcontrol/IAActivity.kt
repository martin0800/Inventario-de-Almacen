package com.example.stockcontrol

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class IAActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        val consulta = findViewById<EditText>(R.id.etConsultaIA)
        val spinner = findViewById<Spinner>(R.id.spConsultaIA)
        val btnConsultar = findViewById<Button>(R.id.btnConsultarIA)
        val btnVolver = findViewById<Button>(R.id.btnVolverIA)
        val respuesta = findViewById<TextView>(R.id.tvRespuestaIA)

        val opciones = arrayOf(
            "Selecciona una opción",
            "Consultar stock",
            "Recomendación de inventario",
            "Consultar productos"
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

        btnConsultar.setOnClickListener {

            val texto = consulta.text.toString().trim()

            if (texto.isEmpty()) {
                consulta.error = "Escribe tu consulta"
                consulta.requestFocus()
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

            val opcion = spinner.selectedItem.toString()

            respuesta.text = when (opcion) {
                "Consultar stock" ->
                    "Respuesta IA de ejemplo: Revisa las cantidades disponibles del producto $texto y verifica si necesitas reponer existencias."

                "Recomendación de inventario" ->
                    "Respuesta IA de ejemplo: Para $texto, se recomienda mantener un stock adecuado y revisar periódicamente su disponibilidad."

                else ->
                    "Respuesta IA de ejemplo: La consulta sobre $texto fue recibida correctamente."
            }
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}