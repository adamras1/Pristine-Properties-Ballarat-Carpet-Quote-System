package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pristineproperties.quotecalculator.data.HALLWAY_LARGE_RATE
import com.pristineproperties.quotecalculator.data.HALLWAY_SMALL_RATE
import com.pristineproperties.quotecalculator.data.HallwayEntry
import com.pristineproperties.quotecalculator.data.HallwaySize
import com.pristineproperties.quotecalculator.ui.components.TealCheckbox
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun HallwayScreen(
    entries: List<HallwayEntry>,
    currencySymbol: String,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onNameChange: (String, String) -> Unit,
    onToggleSize: (String, HallwaySize) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(entries, key = { it.id }) { entry ->
            HallwayCard(
                entry = entry,
                currencySymbol = currencySymbol,
                canDelete = entries.size > 1,
                onDelete = { onRemove(entry.id) },
                onNameChange = { onNameChange(entry.id, it) },
                onToggleSize = { onToggleSize(entry.id, it) }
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
                Text("Add Hallway", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun HallwayCard(
    entry: HallwayEntry,
    currencySymbol: String,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onNameChange: (String) -> Unit,
    onToggleSize: (HallwaySize) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        color = White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = entry.name,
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

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SizeOption(
                    label = "Small",
                    price = "$currencySymbol${HALLWAY_SMALL_RATE.format(2)}",
                    selected = entry.size == HallwaySize.SMALL,
                    onSelect = { onToggleSize(HallwaySize.SMALL) },
                    modifier = Modifier.weight(1f)
                )
                SizeOption(
                    label = "Large",
                    price = "$currencySymbol${HALLWAY_LARGE_RATE.format(2)}",
                    selected = entry.size == HallwaySize.LARGE,
                    onSelect = { onToggleSize(HallwaySize.LARGE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SizeOption(
    label: String,
    price: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) Teal500 else Slate200
    val bgColor = if (selected) Teal50 else White

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TealCheckbox(checked = selected, onToggle = onSelect)
            Column {
                Text(label, style = MaterialTheme.typography.titleSmall, color = Slate700)
                Text(
                    price,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) Teal600 else Slate400
                )
            }
        }
    }
}
