package com.example.stockcontrol

data class Producto(
    val codigo: String = "",
    val nombre: String,
    val descripcion: String = "",
    val precio: Double,
    var cantidad: Int,
    val stockMinimo: Int = 0
) {
    // Propiedad utilizada por el nuevo RecyclerView
    var stock: Int
        get() = cantidad
        set(value) {
            cantidad = value
        }
}