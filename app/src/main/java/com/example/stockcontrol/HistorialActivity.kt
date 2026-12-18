package com.example.stockcontrol

import android.widget.Toast
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

class HistorialActivity : AppCompatActivity() {

    private lateinit var firestoreService: FirestoreService
    private lateinit var tvTotalMovimientos: TextView
    private lateinit var contenedorMovimientos: LinearLayout
    private lateinit var tvSinMovimientos: TextView
    private lateinit var btnVolverHistorial: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        firestoreService = FirestoreService()

        tvTotalMovimientos = findViewById(R.id.tvTotalMovimientos)
        contenedorMovimientos = findViewById(R.id.contenedorMovimientos)
        tvSinMovimientos = findViewById(R.id.tvSinMovimientos)
        btnVolverHistorial = findViewById(R.id.btnVolverHistorial)

        btnVolverHistorial.setOnClickListener {
            finish()
        }

        cargarHistorial()
    }

    private fun cargarHistorial() {

        firestoreService.obtenerMovimientos(

            onSuccess = { movimientos ->

                contenedorMovimientos.removeAllViews()

                val ordenados = movimientos.sortedByDescending {
                    (it["fecha"] as? Timestamp)?.toDate()?.time ?: 0L
                }

                tvTotalMovimientos.text =
                    "Total de movimientos: ${ordenados.size}"

                if (ordenados.isEmpty()) {
                    tvSinMovimientos.visibility = View.VISIBLE
                    return@obtenerMovimientos
                }

                tvSinMovimientos.visibility = View.GONE

                val formatoFecha =
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

                ordenados.forEach { movimiento ->

                    val tipo = movimiento["tipo"]?.toString() ?: "Movimiento"
                    val nombre = movimiento["nombreProducto"]?.toString() ?: "Producto"
                    val codigo = movimiento["codigoProducto"]?.toString() ?: ""
                    val cantidad = movimiento["cantidad"]?.toString() ?: "0"
                    val anterior = movimiento["stockAnterior"]?.toString() ?: "0"
                    val nuevo = movimiento["stockNuevo"]?.toString() ?: "0"
                    val observacion = movimiento["observacion"]?.toString()
                        ?.ifBlank { "Sin observaciones" }
                        ?: "Sin observaciones"

                    val fecha = (movimiento["fecha"] as? Timestamp)
                        ?.toDate()
                        ?.let { formatoFecha.format(it) }
                        ?: "Fecha pendiente"

                    // Tarjeta del movimiento
                    val tarjeta = LinearLayout(this).apply {

                        orientation = LinearLayout.VERTICAL
                        setPadding(28, 24, 28, 24)

                        val fondo = GradientDrawable().apply {
                            setColor(Color.rgb(35, 55, 46))
                            cornerRadius = 22f
                            setStroke(2, Color.rgb(75, 160, 115))
                        }

                        background = fondo
                    }

                    // Título de la tarjeta
                    val titulo = TextView(this).apply {
                        text = if (tipo == "ENTRADA") {
                            "⬆ ENTRADA DE PRODUCTO"
                        } else {
                            "⬇ SALIDA DE PRODUCTO"
                        }

                        textSize = 17f
                        setTypeface(null, Typeface.BOLD)

                        setTextColor(
                            if (tipo == "ENTRADA") {
                                Color.rgb(100, 220, 150)
                            } else {
                                Color.rgb(255, 150, 130)
                            }
                        )

                        setPadding(0, 0, 0, 14)
                    }

                    tarjeta.addView(titulo)

                    // Información del movimiento
                    val informacion = TextView(this).apply {

                        text = """
                            Producto: $nombre
                            Código: $codigo
                            Cantidad: $cantidad unidades

                            Stock anterior: $anterior
                            Stock nuevo: $nuevo

                            Observación: $observacion

                            Fecha: $fecha
                        """.trimIndent()

                        textSize = 15f
                        setTextColor(Color.WHITE)
                        setLineSpacing(5f, 1f)
                    }

                    tarjeta.addView(informacion)

                    val parametros = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    parametros.setMargins(0, 0, 0, 20)

                    contenedorMovimientos.addView(tarjeta, parametros)
                }
            },

            onError = { error ->

                tvSinMovimientos.visibility = View.VISIBLE

                Toast.makeText(
                    this,
                    error,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}