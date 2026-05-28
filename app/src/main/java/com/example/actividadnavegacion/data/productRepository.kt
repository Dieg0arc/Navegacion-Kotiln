package com.example.actividadnavegacion.data

object ProductRepository {

    private val _productos = mutableListOf<Producto>()

    val productos: List<Producto>
        get() = _productos.toList()

    fun agregar(producto: Producto) {
        _productos.add(producto)
    }
}