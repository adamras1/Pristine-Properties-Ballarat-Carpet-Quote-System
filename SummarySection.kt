package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pristineproperties.quotecalculator.data.*
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun SummarySection(
    bedrooms: List<Room>,
    lounges: List<Room>,
    hallwayEntries: List<HallwayEntry>,
    stairStepCount: Int,
    settings: PricingSettings,
    jimsLeadChecked: Boolean,
    onReset: () -> Unit
) {
    val sym = settings.currencySymbol
    val ppm = settings.pricePerSqm
    val minCharge = settings.minimumCharge

    // Build category summaries
    data class RoomItem(val name: String, val area: Double, val price: Double)
    data class CatSummary(val label: String, val items: List<RoomItem>, val totalArea: Double, val totalPrice: Double)

    fun List<Room>.toSummary(label: String): CatSummary? {
        val items = mapNotNull { r ->
            val l = r.length.toDoubleOrNull() ?: 0.0
            val w = r.width.toDoubleOrNull() ?: 0.0
            val area = l * w
            if (area > 0) RoomItem(r.name, area, area * ppm) else null
        }
        if (items.isEmpty()) return null
        return CatSummary(label, items, items.sumOf { it.area }, items.sumOf { it.price })
    }

    val catSummaries = listOfNotNull(
        bedrooms.toSummary("Bedrooms"),
        lounges.toSummary("Lounge")
    )

    val hallwayItems = hallwayEntries.filter { it.size != null }.map { e ->
        Triple(e.name, e.size!!, if (e.size == HallwaySize.SMALL) HALLWAY_SMALL_RATE else HALLWAY_LARGE_RATE)
    }
    val hallwayTotal = hallwayItems.sumOf { it.third }
    val stairsTotal = stairStepCount * STAIRS_RATE_PER_STEP

    val grandArea = catSummaries.sumOf { it.totalArea }
    val rawRoomsTotal = catSummaries.sumOf { it.totalPrice }
    val roomsTotal = if (catSummaries.isNotEmpty()) maxOf(rawRoomsTotal, minCharge) else 0.0
    val grandTotal = roomsTotal + hallwayTotal + stairsTotal + if (jimsLeadChecked) JIMS_LEAD_RATE else 0.0

    val hasData = catSummaries.isNotEmpty() || hallwayItems.isNotEmpty() || stairStepCount > 0 || jimsLeadChecked

    HorizontalDivider(color = Slate200)

    if (!hasData) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Add room dimensions above to see your quote",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "QUOTE SUMMARY",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500
            )
            TextButton(
                onClick = onReset,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = Slate400)
                Spacer(Modifier.width(4.dp))
                Text("Reset", style = MaterialTheme.typography.bodySmall, color = Slate400)
            }
        }

        // Scrollable summary items
        Column(
            modifier = Modifier
                .heightIn(max = 200.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            catSummaries.forEach { cat ->
                SummaryCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat.label, style = MaterialTheme.typography.titleSmall, color = Slate600)
                        Text(
                            "${cat.totalArea.format(2)} m² — $sym${cat.totalPrice.format(2)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate600
                        )
                    }
                    cat.items.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.name, style = MaterialTheme.typography.bodySmall, color = Slate400)
                            Text(
                                "${item.area.format(2)} m² · $sym${item.price.format(2)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }
                }
            }

            if (hallwayItems.isNotEmpty()) {
                SummaryCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Hallway", style = MaterialTheme.typography.titleSmall, color = Slate600)
                        Text("$sym${hallwayTotal.format(2)}", style = MaterialTheme.typography.titleSmall, color = Slate600)
                    }
                    hallwayItems.forEach { (name, size, price) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, style = MaterialTheme.typography.bodySmall, color = Slate400)
                            Text(
                                "${size.name.lowercase().replaceFirstChar { it.uppercase() }} — $sym${price.format(2)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }
                }
            }

            if (stairStepCount > 0) {
                SummaryCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Stairs", style = MaterialTheme.typography.titleSmall, color = Slate600)
                        Text(
                            "$stairStepCount steps — $sym${stairsTotal.format(2)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate600
                        )
                    }
                }
            }

            if (jimsLeadChecked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Amber50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jim's Lead", style = MaterialTheme.typography.titleSmall, color = Amber700)
                        Text(
                            "Flat Rate — $sym${JIMS_LEAD_RATE.format(2)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Amber700
                        )
                    }
                }
            }
        }

        // Grand total box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Teal600)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Total Area", style = MaterialTheme.typography.labelSmall, color = Teal200)
                Text("${grandArea.format(2)} m²", style = MaterialTheme.typography.titleMedium, color = White)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Total Price", style = MaterialTheme.typography.labelSmall, color = Teal200)
                Text("$sym${grandTotal.format(2)}", style = MaterialTheme.typography.headlineMedium, color = White)
            }
        }

        // Rate footnote
        Text(
            buildString {
                append("@ $sym${ppm.format(2)}/m²")
                if (minCharge > 0) append(" · min. charge $sym${minCharge.format(2)}")
            },
            style = MaterialTheme.typography.labelSmall,
            color = Slate400,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun SummaryCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Slate50,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}
