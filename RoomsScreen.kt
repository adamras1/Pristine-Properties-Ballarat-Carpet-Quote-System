package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pristineproperties.quotecalculator.data.Room
import com.pristineproperties.quotecalculator.data.RoomCategory
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun RoomsScreen(
    category: RoomCategory,
    rooms: List<Room>,
    pricePerSqm: Double,
    currencySymbol: String,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onUpdate: (id: String, name: String?, length: String?, width: String?) -> Unit
) {
    val label = if (category == RoomCategory.BEDROOMS) "Bedroom" else "Lounge"

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(rooms, key = { it.id }) { room ->
            RoomCard(
                room = room,
                pricePerSqm = pricePerSqm,
                currencySymbol = currencySymbol,
                canDelete = rooms.size > 1,
                onDelete = { onRemove(room.id) },
                onNameChange = { onUpdate(room.id, it, null, null) },
                onLengthChange = { onUpdate(room.id, null, it, null) },
                onWidthChange = { onUpdate(room.id, null, null, it) }
            )
        }

        item {
            OutlinedButton(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, Teal400),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add $label", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun RoomCard(
    room: Room,
    pricePerSqm: Double,
    currencySymbol: String,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onNameChange: (String) -> Unit,
    onLengthChange: (String) -> Unit,
    onWidthChange: (String) -> Unit
) {
    val l = room.length.toDoubleOrNull() ?: 0.0
    val w = room.width.toDoubleOrNull() ?: 0.0
    val area = l * w
    val price = area * pricePerSqm
    val hasData = area > 0

    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        color = White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Name row
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = room.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.titleSmall,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal500,
                        unfocusedBorderColor = Slate200,
                        focusedContainerColor = White,
                        unfocusedContainerColor = White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                if (canDelete) {
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }

            // Length / Width inputs
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DimensionField(
                    label = "Length (m)",
                    value = room.length,
                    onChange = onLengthChange,
                    modifier = Modifier.weight(1f)
                )
                DimensionField(
                    label = "Width (m)",
                    value = room.width,
                    onChange = onWidthChange,
                    modifier = Modifier.weight(1f)
                )
            }

            // Area / price display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasData) Teal50 else Slate50)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Area", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    Text(
                        "${area.format(2)} m²",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (hasData) Teal700 else Slate300
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Price", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    Text(
                        "$currencySymbol${price.format(2)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (hasData) Teal600 else Slate300
                    )
                }
            }
        }
    }
}

@Composable
private fun DimensionField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal500,
            unfocusedBorderColor = Slate200,
            focusedContainerColor = White,
            unfocusedContainerColor = White
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

fun Double.format(decimals: Int) = "%.${decimals}f".format(this)
