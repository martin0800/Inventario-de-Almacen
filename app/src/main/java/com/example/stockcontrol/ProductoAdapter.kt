package com.example.stockcontrol

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ProductoAdapter(
    private val productos: MutableList<Producto>,
    private val alSeleccionar: (Producto) -> Unit,
    private val alVender: (Producto, () -> Unit, (String) -> Unit) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nombre: TextView = itemView.findViewById(R.id.txtNombreProducto)
        val precio: TextView = itemView.findViewById(R.id.txtPrecioProducto)
        val stock: TextView = itemView.findViewById(R.id.txtStockProducto)
        val botonVender: Button = itemView.findViewById(R.id.btnVenderProducto)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)

        return ProductoViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: ProductoViewHolder,
        position: Int
    ) {
        val producto = productos[position]

        holder.nombre.text = producto.nombre
        holder.precio.text = "Precio: $${producto.precio}"
        holder.stock.text = "Stock: ${producto.stock}"

        holder.itemView.setOnClickListener {
            alSeleccionar(producto)
        }

        holder.botonVender.setOnClickListener {
            if (producto.stock > 0) {

                alVender(
                    producto,
                    {
                        producto.stock--
                        holder.stock.text = "Stock: ${producto.stock}"

                        Toast.makeText(
                            holder.itemView.context,
                            "Venta registrada correctamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    { error ->
                        Toast.makeText(
                            holder.itemView.context,
                            error,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )

            } else {
                Toast.makeText(
                    holder.itemView.context,
                    "No hay stock disponible",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount(): Int = productos.size
}