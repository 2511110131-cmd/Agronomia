package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AgroGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTransportDialog(
    initialCropName: String = "",
    initialOrigin: String = "Chanchamayo, Junín",
    initialTons: Double = 10.0,
    onDismiss: () -> Unit,
    onSubmit: (
        cropName: String,
        origin: String,
        destination: String,
        tonnage: Double,
        cargoType: String
    ) -> Unit
) {
    var cropName by remember { mutableStateOf(initialCropName.ifBlank { "Palta Hass" }) }
    var origin by remember { mutableStateOf(initialOrigin) }
    var destination by remember { mutableStateOf("Mercado Mayorista Santa Anita, Lima") }
    var tonnageText by remember { mutableStateOf(initialTons.toString()) }

    var selectedCargoType by remember { mutableStateOf("Camión Baranda") }
    var cargoExpanded by remember { mutableStateOf(false) }

    val cargoTypes = listOf("Camión Baranda", "Furgón Refrigerado", "Sacos / Malla", "Volquete Granel")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🚛 Solicitar Flete de Carga",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it },
                    label = { Text("Carga / Producto") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Origen (ej: Chanchamayo, Junín)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destino (ej: Mercado Mayorista Lima)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tonnageText,
                    onValueChange = { tonnageText = it },
                    label = { Text("Peso Total (Toneladas)") },
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = cargoExpanded,
                    onExpandedChange = { cargoExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCargoType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de Unidad Requerida") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cargoExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = cargoExpanded,
                        onDismissRequest = { cargoExpanded = false }
                    ) {
                        cargoTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    selectedCargoType = type
                                    cargoExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cropName.isNotBlank() && origin.isNotBlank() && destination.isNotBlank()) {
                        val tons = tonnageText.toDoubleOrNull() ?: 5.0
                        onSubmit(cropName, origin, destination, tons, selectedCargoType)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                modifier = Modifier.testTag("confirm_transport_button")
            ) {
                Text("Publicar Solicitud de Flete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
