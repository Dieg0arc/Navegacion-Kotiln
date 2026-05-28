package com.example.actividadnavegacion

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.actividadnavegacion.data.Producto
import com.example.actividadnavegacion.data.ProductRepository
import com.example.actividadnavegacion.data.TipoProducto
import com.example.actividadnavegacion.ui.theme.ActividadnavegacionTheme

class RegistroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ActividadnavegacionTheme {
                PantallaRegistro(
                    onIrAConsulta = {
                        startActivity(Intent(this, ConsultaActivity::class.java))
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    onIrAConsulta: () -> Unit = {}
) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf<TipoProducto?>(null) }
    var dropdownExpandido by remember { mutableStateOf(false) }
    var mostrarErrores by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Producto") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del producto") },
                modifier = Modifier.fillMaxWidth(),
                isError = mostrarErrores && nombre.isBlank(),
                supportingText = {
                    if (mostrarErrores && nombre.isBlank()) {
                        Text("El nombre es requerido")
                    }
                },
                singleLine = true
            )

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = mostrarErrores && !esPrecioValido(precio),
                supportingText = {
                    if (mostrarErrores && !esPrecioValido(precio)) {
                        Text("Ingresa un precio válido mayor a 0")
                    }
                },
                singleLine = true,
                prefix = { Text("$") }
            )

            ExposedDropdownMenuBox(
                expanded = dropdownExpandido,
                onExpandedChange = { dropdownExpandido = !dropdownExpandido }
            ) {
                OutlinedTextField(
                    value = tipoSeleccionado?.etiqueta ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de producto") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpandido)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    isError = mostrarErrores && tipoSeleccionado == null,
                    supportingText = {
                        if (mostrarErrores && tipoSeleccionado == null) {
                            Text("Selecciona un tipo")
                        }
                    }
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpandido,
                    onDismissRequest = { dropdownExpandido = false }
                ) {
                    TipoProducto.entries.forEach { tipo ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = tipo.icono,
                                        contentDescription = tipo.etiqueta
                                    )
                                    Text(tipo.etiqueta)
                                }
                            },
                            onClick = {
                                tipoSeleccionado = tipo
                                dropdownExpandido = false
                            }
                        )
                    }
                }
            }

            tipoSeleccionado?.let { tipo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = tipo.icono,
                            contentDescription = tipo.etiqueta,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Categoría: ${tipo.etiqueta}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    mostrarErrores = true

                    if (nombre.isBlank() || !esPrecioValido(precio) || tipoSeleccionado == null) {
                        return@Button
                    }

                    val producto = Producto(
                        nombre = nombre.trim(),
                        precio = precio.toDouble(),
                        tipo = tipoSeleccionado!!
                    )

                    ProductRepository.agregar(producto)

                    Toast.makeText(
                        context,
                        "${producto.nombre} registrado",
                        Toast.LENGTH_SHORT
                    ).show()

                    nombre = ""
                    precio = ""
                    tipoSeleccionado = null
                    mostrarErrores = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Registrar Producto")
            }

            OutlinedButton(
                onClick = onIrAConsulta,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Ver Inventario")
            }
        }
    }
}

private fun esPrecioValido(valor: String): Boolean {
    val numero = valor.toDoubleOrNull() ?: return false
    return numero > 0
}