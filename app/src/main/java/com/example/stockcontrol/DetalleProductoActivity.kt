package com.example.stockcontrol

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleProductoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_producto)

        val codigo = intent.getStringExtra("codigo") ?: ""
        val nombre = intent.getStringExtra("nombre") ?: ""
        val descripcion = intent.getStringExtra("descripcion") ?: ""
        val precio = intent.getDoubleExtra("precio", 0.0)
        val cantidad = intent.getIntExtra("cantidad", 0)
        val stockMinimo = intent.getIntExtra("stockMinimo", 0)

        findViewById<TextView>(R.id.tvDetalleCodigo).text = "Código: $codigo"
        findViewById<TextView>(R.id.tvDetalleNombre).text = nombre
        findViewById<TextView>(R.id.tvDetalleDescripcion).text =
            "Descripción: $descripcion"
        findViewById<TextView>(R.id.tvDetallePrecio).text =
            "Precio: $precio"
        findViewById<TextView>(R.id.tvDetalleCantidad).text =
            "Cantidad: $cantidad"
        findViewById<TextView>(R.id.tvDetalleStockMinimo).text =
            "Stock mínimo: $stockMinimo"

        findViewById<TextView>(R.id.tvDetalleEstado).text =
            if (cantidad <= stockMinimo) {
                "Estado: STOCK BAJO"
            } else {
                "Estado: DISPONIBLE"
            }

        findViewById<Button>(R.id.btnVolverDetalle).setOnClickListener {
            finish()
        }
    }
}