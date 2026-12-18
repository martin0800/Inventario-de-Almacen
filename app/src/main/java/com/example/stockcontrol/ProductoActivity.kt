package com.example.stockcontrol

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ProductoActivity : AppCompatActivity() {

    private lateinit var firestoreService: FirestoreService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_producto)

        firestoreService = FirestoreService()

        val codigo = findViewById<EditText>(R.id.etCodigoProducto)
        val nombre = findViewById<EditText>(R.id.etNombreProducto)
        val descripcion = findViewById<EditText>(R.id.etDescripcionProducto)
        val precio = findViewById<EditText>(R.id.etPrecioProducto)
        val cantidad = findViewById<EditText>(R.id.etCantidadProducto)
        val stockMinimo = findViewById<EditText>(R.id.etStockMinimoProducto)

        val spinner = findViewById<Spinner>(R.id.spOpcionesProducto)
        val boton = findViewById<Button>(R.id.btnBuscarProducto)
        val volver = findViewById<Button>(R.id.btnVolverProducto)
        val resultado = findViewById<TextView>(R.id.tvResultadoProducto)

        val opciones = arrayOf(
            "Selecciona una opción",
            "Registrar producto",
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

        volver.setOnClickListener {
            finish()
        }

        boton.setOnClickListener {

            val nombreTexto = nombre.text.toString().trim()
            val opcion = spinner.selectedItem.toString()

            if (spinner.selectedItemPosition == 0) {
                mensaje("Selecciona una operación")
                return@setOnClickListener
            }

            when (opcion) {

                "Registrar producto" -> {

                    val codigoTexto = codigo.text.toString().trim()
                    val descripcionTexto = descripcion.text.toString().trim()
                    val precioTexto = precio.text.toString().trim()
                    val cantidadTexto = cantidad.text.toString().trim()
                    val minimoTexto = stockMinimo.text.toString().trim()

                    if (nombreTexto.isEmpty()) {
                        nombre.error = "Ingresa el nombre"
                        return@setOnClickListener
                    }

                    if (precioTexto.isEmpty() ||
                        cantidadTexto.isEmpty() ||
                        minimoTexto.isEmpty()
                    ) {
                        mensaje("Completa precio, cantidad y stock mínimo")
                        return@setOnClickListener
                    }

                    val precioValor = precioTexto.toDoubleOrNull()
                    val cantidadValor = cantidadTexto.toIntOrNull()
                    val minimoValor = minimoTexto.toIntOrNull()

                    if (precioValor == null || precioValor < 0 ||
                        cantidadValor == null || cantidadValor < 0 ||
                        minimoValor == null || minimoValor < 0
                    ) {
                        mensaje("Verifica los valores ingresados")
                        return@setOnClickListener
                    }

                    val producto = Producto(
                        codigo = codigoTexto,
                        nombre = nombreTexto,
                        descripcion = descripcionTexto,
                        precio = precioValor,
                        cantidad = cantidadValor,
                        stockMinimo = minimoValor
                    )

                    boton.isEnabled = false

                    firestoreService.guardarProducto(
                        producto,

                        onSuccess = {
                            boton.isEnabled = true
                            resultado.text = "Producto registrado correctamente"

                            mensaje("Producto guardado en Firestore")
                        },

                        onError = { error ->
                            boton.isEnabled = true
                            mensaje(error)
                        }
                    )
                }

                "Buscar por nombre",
                "Consultar disponibilidad",
                "Consultar precio" -> {

                    if (nombreTexto.isEmpty()) {
                        nombre.error = "Ingresa el nombre del producto"
                        return@setOnClickListener
                    }

                    firestoreService.obtenerProductos(

                        onSuccess = { productos ->

                            val encontrado = productos.firstOrNull {
                                it.nombre.equals(nombreTexto, ignoreCase = true)
                            }

                            if (encontrado == null) {
                                resultado.text = "Producto no encontrado"
                                return@obtenerProductos
                            }

                            resultado.text = when (opcion) {

                                "Buscar por nombre" ->
                                    "Producto: ${encontrado.nombre}\n" +
                                            "Código: ${encontrado.codigo}\n" +
                                            "Descripción: ${encontrado.descripcion}\n" +
                                            "Precio: ${encontrado.precio}\n" +
                                            "Stock: ${encontrado.cantidad}"

                                "Consultar disponibilidad" ->
                                    "Producto: ${encontrado.nombre}\n" +
                                            "Cantidad disponible: ${encontrado.cantidad}\n" +
                                            "Stock mínimo: ${encontrado.stockMinimo}"

                                else ->
                                    "Producto: ${encontrado.nombre}\n" +
                                            "Precio: ${encontrado.precio}"
                            }
                        },

                        onError = { error ->
                            mensaje(error)
                        }
                    )
                }
            }
        }
    }

    private fun mensaje(texto: String) {
        Toast.makeText(
            this,
            texto,
            Toast.LENGTH_LONG
        ).show()
    }
}