package com.example.stockcontrol

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreService {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Obtener la colección del usuario conectado
    private fun obtenerColeccionProductos() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("usuarios")
                .document(uid)
                .collection("productos")
        }

    // Registrar producto
    fun guardarProducto(
        producto: Producto,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        val coleccion = obtenerColeccionProductos()

        if (coleccion == null) {
            onError("No hay una sesión iniciada")
            return
        }

        val codigo = producto.codigo.ifBlank {
            coleccion.document().id
        }

        val datos = hashMapOf(
            "codigo" to codigo,
            "nombre" to producto.nombre,
            "descripcion" to producto.descripcion,
            "precio" to producto.precio,
            "cantidad" to producto.cantidad,
            "stockMinimo" to producto.stockMinimo
        )

        coleccion.document(codigo)
            .set(datos)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Error al guardar el producto")
            }
    }

    // Consultar productos
    fun obtenerProductos(
        onSuccess: (List<Producto>) -> Unit,
        onError: (String) -> Unit
    ) {

        val coleccion = obtenerColeccionProductos()

        if (coleccion == null) {
            onError("No hay una sesión iniciada")
            return
        }

        coleccion.get()
            .addOnSuccessListener { resultado ->

                val lista = resultado.documents.mapNotNull { documento ->

                    val nombre = documento.getString("nombre")
                        ?: return@mapNotNull null

                    Producto(
                        codigo = documento.getString("codigo")
                            ?: documento.id,

                        nombre = nombre,

                        descripcion = documento.getString("descripcion") ?: "",

                        precio = documento.getDouble("precio") ?: 0.0,

                        cantidad = (documento.getLong("cantidad") ?: 0L).toInt(),

                        stockMinimo = (documento.getLong("stockMinimo") ?: 0L).toInt()
                    )
                }

                onSuccess(lista)
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Error al consultar productos")
            }
    }
    // Registrar entrada de mercadería
    fun registrarEntrada(
        codigo: String,
        cantidadEntrada: Int,
        observacion: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onError("No hay una sesión iniciada")
            return
        }

        if (cantidadEntrada <= 0) {
            onError("La cantidad debe ser mayor que cero")
            return
        }

        val productoRef = db.collection("usuarios")
            .document(uid)
            .collection("productos")
            .document(codigo)

        val movimientoRef = db.collection("usuarios")
            .document(uid)
            .collection("movimientos")
            .document()

        db.runTransaction { transaction ->

            val documento = transaction.get(productoRef)

            if (!documento.exists()) {
                throw Exception("El producto no existe")
            }

            val stockActual = documento.getLong("cantidad") ?: 0L
            val nuevoStock = stockActual + cantidadEntrada

            transaction.update(productoRef, "cantidad", nuevoStock)

            val movimiento = hashMapOf(
                "tipo" to "ENTRADA",
                "codigoProducto" to codigo,
                "nombreProducto" to (documento.getString("nombre") ?: ""),
                "cantidad" to cantidadEntrada,
                "stockAnterior" to stockActual,
                "stockNuevo" to nuevoStock,
                "observacion" to observacion,
                "fecha" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            transaction.set(movimientoRef, movimiento)

        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { error ->
            onError(error.message ?: "No se pudo registrar la entrada")
        }
    }


    // Consultar movimientos
    fun obtenerMovimientos(
        onSuccess: (List<Map<String, Any?>>) -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onError("No hay una sesión iniciada")
            return
        }

        db.collection("usuarios")
            .document(uid)
            .collection("movimientos")
            .get()
            .addOnSuccessListener { resultado ->
                val movimientos = resultado.documents.map { documento ->
                    documento.data ?: emptyMap()
                }
                onSuccess(movimientos)
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Error al consultar movimientos")
            }
    }
    // Registrar salida de mercadería
    fun registrarSalida(
        codigo: String,
        cantidadSalida: Int,
        observacion: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onError("No hay una sesión iniciada")
            return
        }

        if (cantidadSalida <= 0) {
            onError("La cantidad debe ser mayor que cero")
            return
        }

        val productoRef = db.collection("usuarios")
            .document(uid)
            .collection("productos")
            .document(codigo)

        val movimientoRef = db.collection("usuarios")
            .document(uid)
            .collection("movimientos")
            .document()

        db.runTransaction { transaction ->

            val documento = transaction.get(productoRef)

            if (!documento.exists()) {
                throw Exception("El producto no existe")
            }

            val stockActual = documento.getLong("cantidad") ?: 0L

            if (stockActual < cantidadSalida) {
                throw Exception("Stock insuficiente. Disponible: $stockActual")
            }

            val nuevoStock = stockActual - cantidadSalida

            transaction.update(productoRef, "cantidad", nuevoStock)

            val movimiento = hashMapOf(
                "tipo" to "SALIDA",
                "codigoProducto" to codigo,
                "nombreProducto" to (documento.getString("nombre") ?: ""),
                "cantidad" to cantidadSalida,
                "stockAnterior" to stockActual,
                "stockNuevo" to nuevoStock,
                "observacion" to observacion,
                "fecha" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            transaction.set(movimientoRef, movimiento)

        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { error ->
            onError(error.message ?: "No se pudo registrar la salida")
        }
    }
    // Actualizar stock de un producto en Firestore
    fun actualizarStock(
        codigo: String,
        nuevoStock: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val coleccion = obtenerColeccionProductos()

        if (coleccion == null) {
            onError("No hay una sesión iniciada")
            return
        }

        if (nuevoStock < 0) {
            onError("El stock no puede ser negativo")
            return
        }

        coleccion.document(codigo)
            .update(
                mapOf(
                    "cantidad" to nuevoStock,
                    "stock" to nuevoStock
                )
            )
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Error al actualizar el stock")
            }
    }
    // Eliminar producto de Firestore
    fun eliminarProducto(
        codigo: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val coleccion = obtenerColeccionProductos()

        if (coleccion == null) {
            onError("No hay una sesión iniciada")
            return
        }

        coleccion.document(codigo)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Error al eliminar el producto")
            }
    }}