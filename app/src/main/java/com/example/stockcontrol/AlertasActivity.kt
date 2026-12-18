package com.example.stockcontrol

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.appcompat.app.AppCompatActivity

class AlertasActivity : AppCompatActivity() {

    private lateinit var firestoreService: FirestoreService
    private lateinit var tvTotalAlertas: TextView
    private lateinit var contenedorAlertas: LinearLayout
    private lateinit var tvSinAlertas: TextView
    private lateinit var btnVolverAlertas: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alertas)

        firestoreService = FirestoreService()

        tvTotalAlertas = findViewById(R.id.tvTotalAlertas)
        contenedorAlertas = findViewById(R.id.contenedorAlertas)
        tvSinAlertas = findViewById(R.id.tvSinAlertas)
        btnVolverAlertas = findViewById(R.id.btnVolverAlertas)

        btnVolverAlertas.setOnClickListener {
            finish()
        }

        cargarAlertas()
    }

    private fun cargarAlertas() {

        firestoreService.obtenerProductos(

            onSuccess = { productos ->

                contenedorAlertas.removeAllViews()

                val productosConAlerta = productos.filter {
                    it.cantidad <= it.stockMinimo
                }

                tvTotalAlertas.text =
                    "Productos con alertas: ${productosConAlerta.size}"

                if (productosConAlerta.isEmpty()) {
                    tvSinAlertas.visibility = View.VISIBLE
                    return@obtenerProductos
                }

                tvSinAlertas.visibility = View.GONE

                productosConAlerta.forEach { producto ->

                    val agotado = producto.cantidad <= 0

                    val tarjeta = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(28, 24, 28, 24)

                        background = GradientDrawable().apply {
                            setColor(Color.rgb(35, 55, 46))
                            cornerRadius = 22f
                            setStroke(
                                2,
                                if (agotado) Color.RED
                                else Color.rgb(255, 170, 60)
                            )
                        }
                    }

                    val titulo = TextView(this).apply {
                        text = if (agotado) {
                            "🔴 PRODUCTO AGOTADO"
                        } else {
                            "🟠 STOCK BAJO"
                        }

                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(
                            if (agotado) Color.rgb(255, 100, 100)
                            else Color.rgb(255, 190, 80)
                        )
                    }

                    val detalle = TextView(this).apply {
                        text = """
                            Producto: ${producto.nombre}
                            Código: ${producto.codigo}
                            Stock actual: ${producto.cantidad}
                            Stock mínimo: ${producto.stockMinimo}
                        """.trimIndent()

                        textSize = 16f
                        setTextColor(Color.WHITE)
                        setPadding(0, 15, 0, 0)
                    }

                    tarjeta.addView(titulo)
                    tarjeta.addView(detalle)

                    val parametros = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    parametros.setMargins(0, 0, 0, 20)

                    contenedorAlertas.addView(tarjeta, parametros)
                }
            },

            onError = { error ->
                Toast.makeText(
                    this,
                    error,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}