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
    private val alSeleccionar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nombre: TextView =
            itemView.findViewById(R.id.txtNombreProducto)

        val precio: TextView =
            itemView.findViewById(R.id.txtPrecioProducto)

        val stock: TextView =
            itemView.findViewById(R.id.txtStockProducto)

        val botonVender: Button =
            itemView.findViewById(R.id.btnVenderProducto)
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

        val producto: Producto = productos[position]

        holder.nombre.text = producto.nombre
        holder.precio.text = "Precio: $${producto.precio}"
        holder.stock.text = "Stock: ${producto.stock}"

        // Abrir detalle al tocar el producto
        holder.itemView.setOnClickListener {
            alSeleccionar(producto)
        }

        // Descontar una unidad al vender
        holder.botonVender.setOnClickListener {

            if (producto.stock > 0) {

                producto.stock--

                holder.stock.text = "Stock: ${producto.stock}"

                Toast.makeText(
                    holder.itemView.context,
                    "Venta registrada",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    holder.itemView.context,
                    "No hay stock disponible",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount(): Int {
        return productos.size
    }
}