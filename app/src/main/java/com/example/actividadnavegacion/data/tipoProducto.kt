package com.example.actividadnavegacion.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

enum class TipoProducto(
    val etiqueta: String,
    val icono: ImageVector
) {
    TECNOLOGIA("Tecnología", Icons.Filled.DevicesOther),
    ROPA("Ropa", Icons.Filled.Checkroom),
    ALIMENTOS("Alimentos", Icons.Filled.Restaurant),
    HOGAR("Hogar", Icons.Filled.Home)
}