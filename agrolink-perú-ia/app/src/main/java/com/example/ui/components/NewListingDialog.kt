package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AgroGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewListingDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        cropName: String,
        variety: String,
        category: String,
        department: String,
        province: String,
        quantityTons: Double,
        pricePerKg: Double,
        harvestDate: String,
        isOrganic: Boolean,
        certifications: String
    ) -> Unit
) {
    var cropName by remember { mutableStateOf("") }
    var variety by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Frutas") }
    var categoryExpanded by remember { mutableStateOf(false) }

    var selectedDepartment by remember { mutableStateOf("Junín") }
    var departmentExpanded by remember { mutableStateOf(false) }

    var province by remember { mutableStateOf("Chanchamayo") }
    var quantityTonsText by remember { mutableStateOf("10.0") }
    var pricePerKgText by remember { mutableStateOf("5.50") }
    var harvestDate by remember { mutableStateOf("20 Ago 2026") }
    var isOrganic by remember { mutableStateOf(true) }
    var certifications by remember { mutableStateOf("GlobalGAP, Orgánico SENASA") }

    val categories = listOf("Frutas", "Tubérculos", "Cereales", "Café y Cacao", "Hortalizas")
    val departments = listOf("Junín", "Cusco", "Piura", "Huánuco", "Cajamarca", "Puno", "Ica", "Lima", "La Libertad", "San Martín")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🌾 Publicar Lote Agrícola",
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
                    label = { Text("Nombre del Cultivo (ej: Palta Hass)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_crop_name")
                )

                OutlinedTextField(
                    value = variety,
                    onValueChange = { variety = it },
                    label = { Text("Variedad / Calidad") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Department Dropdown
                ExposedDropdownMenuBox(
                    expanded = departmentExpanded,
                    onExpandedChange = { departmentExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedDepartment,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Región / Departamento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = departmentExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = departmentExpanded,
                        onDismissRequest = { departmentExpanded = false }
                    ) {
                        departments.forEach { dep ->
                            DropdownMenuItem(
                                text = { Text(dep) },
                                onClick = {
                                    selectedDepartment = dep
                                    departmentExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = province,
                    onValueChange = { province = it },
                    label = { Text("Provincia / Distrito") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityTonsText,
                        onValueChange = { quantityTonsText = it },
                        label = { Text("Cantidad (Tons)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pricePerKgText,
                        onValueChange = { pricePerKgText = it },
                        label = { Text("Precio (S/ por kg)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = harvestDate,
                    onValueChange = { harvestDate = it },
                    label = { Text("Fecha de Cosecha / Disponible") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = certifications,
                    onValueChange = { certifications = it },
                    label = { Text("Certificaciones (SENASA, GlobalGAP)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isOrganic,
                        onCheckedChange = { isOrganic = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Es Cosecha Orgánica Certificada")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cropName.isNotBlank()) {
                        val qty = quantityTonsText.toDoubleOrNull() ?: 5.0
                        val price = pricePerKgText.toDoubleOrNull() ?: 4.0
                        onSubmit(
                            cropName,
                            variety,
                            selectedCategory,
                            selectedDepartment,
                            province,
                            qty,
                            price,
                            harvestDate,
                            isOrganic,
                            certifications
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                modifier = Modifier.testTag("confirm_publish_button")
            ) {
                Text("Publicar Oferta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
