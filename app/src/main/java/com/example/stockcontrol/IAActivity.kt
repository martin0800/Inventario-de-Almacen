package com.example.stockcontrol

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import java.text.SimpleDateFormat
import java.util.Locale

class IAActivity : AppCompatActivity() {

    private lateinit var firestoreService: FirestoreService
    private lateinit var consulta: EditText
    private lateinit var spinner: Spinner
    private lateinit var btnConsultar: Button
    private lateinit var btnVolver: Button
    private lateinit var respuesta: TextView

    // Modelo Gemini
    private val modelo by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel(getString(R.string.gemini_model))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        firestoreService = FirestoreService()

        consulta = findViewById(R.id.etConsultaIA)
        spinner = findViewById(R.id.spConsultaIA)
        btnConsultar = findViewById(R.id.btnConsultarIA)
        btnVolver = findViewById(R.id.btnVolverIA)
        respuesta = findViewById(R.id.tvRespuestaIA)

        configurarOpciones()

        btnConsultar.setOnClickListener {
            iniciarConsulta()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    // Opciones del asistente
    private fun configurarOpciones() {

        val opciones = arrayOf(
            "Selecciona una opción",
            "Consultar stock",
            "Recomendación de inventario",
            "Historial de movimientos",
            "Consulta avanzada con Gemini"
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
    }

    // Identificar consulta
    private fun iniciarConsulta() {

        val pregunta = consulta.text.toString().trim()

        if (pregunta.isEmpty()) {
            consulta.error = "Escribe tu consulta"
            consulta.requestFocus()
            return
        }

        if (spinner.selectedItemPosition == 0) {
            Toast.makeText(
                this,
                "Selecciona una opción",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnConsultar.isEnabled = false
        respuesta.text = "Consultando inventario..."

        when (spinner.selectedItem.toString()) {

            "Consultar stock" -> consultarStock(pregunta)

            "Recomendación de inventario" -> recomendarInventario()

            "Historial de movimientos" -> consultarHistorial()

            "Consulta avanzada con Gemini" -> consultaAvanzada(pregunta)
        }
    }

    // CONSULTAR STOCK DIRECTAMENTE EN FIRESTORE
    private fun consultarStock(pregunta: String) {

        firestoreService.obtenerProductos(

            onSuccess = { productos ->

                val texto = pregunta.lowercase(Locale.ROOT)

                val producto = productos.firstOrNull {
                    texto.contains(it.nombre.lowercase(Locale.ROOT)) ||
                            texto.contains(it.codigo.lowercase(Locale.ROOT))
                }

                if (producto == null) {

                    respuesta.text = if (productos.isEmpty()) {
                        "No tienes productos registrados."
                    } else {
                        "No encontré ese producto.\n\nProductos disponibles:\n" +
                                productos.joinToString("\n") {
                                    "• ${it.nombre} (${it.codigo})"
                                }
                    }

                } else {

                    val estado = if (
                        producto.cantidad < producto.stockMinimo
                    ) {
                        "STOCK BAJO: necesita reposición."
                    } else {
                        "STOCK ÓPTIMO."
                    }

                    respuesta.text = """
                        DISPONIBILIDAD DE PRODUCTO

                        Producto: ${producto.nombre}
                        Código: ${producto.codigo}
                        Stock disponible: ${producto.cantidad}
                        Stock mínimo: ${producto.stockMinimo}

                        Estado: $estado
                    """.trimIndent()
                }

                finalizarConsulta()
            },

            onError = {
                mostrarError("Error al consultar Firestore: $it")
            }
        )
    }

    // RECOMENDACIÓN DIRECTA DE INVENTARIO
    private fun recomendarInventario() {

        firestoreService.obtenerProductos(

            onSuccess = { productos ->

                if (productos.isEmpty()) {

                    respuesta.text = "No hay productos registrados."

                } else {

                    val productosBajos = productos.filter {
                        it.cantidad < it.stockMinimo
                    }

                    val resultado = StringBuilder()

                    resultado.append("ANÁLISIS DE INVENTARIO\n\n")
                    resultado.append("Productos analizados: ${productos.size}\n\n")

                    if (productosBajos.isEmpty()) {

                        resultado.append(
                            "Todos los productos tienen stock suficiente.\n" +
                                    "No se requiere reposición actualmente."
                        )

                    } else {

                        resultado.append("PRODUCTOS QUE NECESITAN REPOSICIÓN:\n\n")

                        productosBajos.forEach { producto ->

                            val faltante =
                                producto.stockMinimo - producto.cantidad

                            resultado.append(
                                """
                                Producto: ${producto.nombre}
                                Stock actual: ${producto.cantidad}
                                Stock mínimo: ${producto.stockMinimo}
                                Faltante: $faltante unidades

                                """.trimIndent()
                            )

                            resultado.append("\n")
                        }
                    }

                    respuesta.text = resultado.toString()
                }

                finalizarConsulta()
            },

            onError = {
                mostrarError("Error al analizar inventario: $it")
            }
        )
    }

    // HISTORIAL DIRECTO DESDE FIRESTORE
    private fun consultarHistorial() {

        firestoreService.obtenerMovimientos(

            onSuccess = { movimientos ->

                if (movimientos.isEmpty()) {

                    respuesta.text = "Todavía no hay movimientos registrados."

                } else {

                    val formato = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                    )

                    val ordenados = movimientos.sortedByDescending {
                        (it["fecha"] as? Timestamp)?.seconds ?: 0L
                    }.take(10)

                    val resultado = StringBuilder()

                    resultado.append("ÚLTIMOS MOVIMIENTOS\n\n")

                    ordenados.forEachIndexed { index, movimiento ->

                        val fecha = movimiento["fecha"] as? Timestamp

                        val fechaTexto = fecha?.toDate()?.let {
                            formato.format(it)
                        } ?: "Fecha no disponible"

                        resultado.append(
                            """
                            Movimiento ${index + 1}
                            Tipo: ${movimiento["tipo"] ?: ""}
                            Producto: ${movimiento["nombreProducto"] ?: ""}
                            Cantidad: ${movimiento["cantidad"] ?: ""}
                            Stock final: ${movimiento["stockNuevo"] ?: ""}
                            Fecha: $fechaTexto

                            """.trimIndent()
                        )

                        resultado.append("\n")
                    }

                    respuesta.text = resultado.toString()
                }

                finalizarConsulta()
            },

            onError = {
                mostrarError("Error al consultar historial: $it")
            }
        )
    }

    // CONSULTA AVANZADA OPTIMIZADA CON GEMINI
    private fun consultaAvanzada(pregunta: String) {

        respuesta.text = "Preparando información del inventario..."

        firestoreService.obtenerProductos(

            onSuccess = { productos ->

                if (productos.isEmpty()) {
                    respuesta.text = "No hay productos para analizar."
                    finalizarConsulta()
                    return@obtenerProductos
                }

                firestoreService.obtenerMovimientos(

                    onSuccess = { movimientos ->

                        // Resumen del inventario
                        val datosProductos = productos.joinToString("\n") {
                            "${it.nombre}: stock ${it.cantidad}, mínimo ${it.stockMinimo}"
                        }

                        // Solo los últimos 5 movimientos
                        val datosMovimientos = movimientos
                            .sortedByDescending {
                                (it["fecha"] as? Timestamp)?.seconds ?: 0L
                            }
                            .take(5)
                            .joinToString("\n") {
                                "${it["tipo"]}: ${it["nombreProducto"]}, " +
                                        "cantidad ${it["cantidad"]}, " +
                                        "stock final ${it["stockNuevo"]}"
                            }

                        // Prompt compacto desde strings.xml
                        val prompt = getString(
                            R.string.gemini_prompt,
                            pregunta,
                            datosProductos,
                            datosMovimientos
                        )

                        consultarGemini(prompt)
                    },

                    onError = {
                        mostrarError("Error al consultar movimientos: $it")
                    }
                )
            },

            onError = {
                mostrarError("Error al consultar productos: $it")
            }
        )
    }

    // GEMINI CON LÍMITE DE ESPERA
    private fun consultarGemini(prompt: String) {

        lifecycleScope.launch {

            try {

                respuesta.text = "Gemini está analizando tu consulta..."

                val resultado = withTimeout(60_000L) {
                    modelo.generateContent(prompt)
                }

                respuesta.text = resultado.text
                    ?.replace("**", "")
                    ?.replace("###", "")
                    ?: "Gemini no generó una respuesta."

            } catch (e: TimeoutCancellationException) {

                respuesta.text =
                    "Gemini está tardando demasiado. Comprueba tu conexión e inténtalo nuevamente."

            } catch (e: Exception) {

                mostrarError(
                    "Error de Gemini: ${e.localizedMessage ?: "Error desconocido"}"
                )

            } finally {
                finalizarConsulta()
            }
        }
    }

    // FINALIZAR CONSULTA
    private fun finalizarConsulta() {
        btnConsultar.isEnabled = true
    }

    // MOSTRAR ERRORES
    private fun mostrarError(mensaje: String) {

        respuesta.text = mensaje
        btnConsultar.isEnabled = true

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }
}