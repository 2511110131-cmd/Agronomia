package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CropListingEntity
import com.example.ui.theme.AgroGreenDark
import com.example.ui.theme.AgroGreenPrimary
import com.example.ui.theme.HarvestGold

@Composable
fun NegotiateDialog(
    crop: CropListingEntity,
    onDismiss: () -> Unit,
    onSendOffer: (targetPriceKg: Double, quantityTons: Double, message: String) -> Unit
) {
    var offerPriceText by remember { mutableStateOf(crop.pricePerKg.toString()) }
    var quantityTonsText by remember { mutableStateOf(crop.quantityTons.toString()) }
    var noteText by remember { mutableStateOf("Hola, me interesa comprar tu lote. Ofrezco pago contra entrega e inspección SENASA.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🤝 Enviar Oferta / Negociación",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Lote: ${crop.cropName} (${crop.variety})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                Surface(
                    color = Color(0xFFFFF8E1),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Precio Solicitado por Vendedor: S/ ${crop.pricePerKg}/kg",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Sugerido por IA Mercado: S/ ${crop.aiSuggestedPrice}/kg",
                            style = MaterialTheme.typography.bodySmall.copy(color = HarvestGold, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = offerPriceText,
                        onValueChange = { offerPriceText = it },
                        label = { Text("Tu Oferta (S/ por kg)") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = quantityTonsText,
                        onValueChange = { quantityTonsText = it },
                        label = { Text("Cantidad (Tons)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Mensaje o Condiciones de Pago") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = offerPriceText.toDoubleOrNull() ?: crop.pricePerKg
                    val qty = quantityTonsText.toDoubleOrNull() ?: crop.quantityTons
                    onSendOffer(price, qty, noteText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
            ) {
                Text("Enviar Contraoferta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
