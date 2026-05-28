package com.example.actividadnavegacion.data

data class Producto(
    val id: Long = System.nanoTime(),
    val nombre: String,
    val precio: Double,
    val tipo: TipoProducto
)