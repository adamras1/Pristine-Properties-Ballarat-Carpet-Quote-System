package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pristineproperties.quotecalculator.data.PricingSettings
import com.pristineproperties.quotecalculator.data.SaveState
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun SettingsDialog(
    settings: PricingSettings,
    saveState: SaveState,
    onDismiss: () -> Unit,
    onSave: (PricingSettings) -> Unit
) {
    var pricePerSqm by remember(settings) { mutableStateOf(settings.pricePerSqm.toString()) }
    var minimumCharge by remember(settings) { mutableStateOf(settings.minimumCharge.toString()) }
    var currencySymbol by remember(settings) { mutableStateOf(settings.currencySymbol) }
    var validationError by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pricing Settings", style = MaterialTheme.typography.titleLarge, color = Slate700)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate500)
                    }
                }

                HorizontalDivider(color = Slate200)

                // Price per sqm
                SettingsField(
                    label = "Price per m²",
                    value = pricePerSqm,
                    prefix = currencySymbol,
                    onChange = { pricePerSqm = it }
                )

                // Minimum charge
                SettingsField(
                    label = "Minimum Charge (optional)",
                    value = minimumCharge,
                    prefix = currencySymbol,
                    onChange = { minimumCharge = it }
                )

                // Currency symbol
                OutlinedTextField(
                    value = currencySymbol,
                    onValueChange = { if (it.length <= 3) currencySymbol = it },
                    label = { Text("Currency Symbol") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal500,
                        unfocusedBorderColor = Slate200,
                        focusedContainerColor = White,
                        unfocusedContainerColor = White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                if (validationError.isNotEmpty()) {
                    Text(validationError, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }

                if (saveState is SaveState.Error) {
                    Text(saveState.message, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }

                // Save button
                Button(
                    onClick = {
                        validationError = ""
                        val ppm = pricePerSqm.toDoubleOrNull()
                        if (ppm == null || ppm <= 0) {
                            validationError = "Price per m² must be greater than 0."
                            return@Button
                        }
                        val min = minimumCharge.toDoubleOrNull() ?: 0.0
                        onSave(settings.copy(pricePerSqm = ppm, minimumCharge = min, currencySymbol = currencySymbol))
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                    enabled = saveState !is SaveState.Saving
                ) {
                    when (saveState) {
                        is SaveState.Saving -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Saving…", color = White)
                        }
                        else -> Text("Save Settings", color = White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    prefix: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        prefix = { Text(prefix, color = Slate500) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal500,
            unfocusedBorderColor = Slate200,
            focusedContainerColor = White,
            unfocusedContainerColor = White
        ),
        shape = RoundedCornerShape(10.dp)
    )
}
