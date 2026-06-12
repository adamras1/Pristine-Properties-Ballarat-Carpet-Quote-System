package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pristineproperties.quotecalculator.data.JIMS_LEAD_RATE
import com.pristineproperties.quotecalculator.ui.components.TealCheckbox
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun JimsLeadScreen(
    checked: Boolean,
    currencySymbol: String,
    onToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 2.dp,
            color = White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Amber50,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        "Jim's Lead",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate700
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(!checked) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        TealCheckbox(checked = checked, onToggle = { onToggle(!checked) })
                        Column {
                            Text(
                                "Apply flat rate charge",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate700
                            )
                            Text(
                                "Fixed fee for Jim's Lead service",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .then(if (checked) Modifier else Modifier)
                    ) {
                        Text(
                            "FLAT RATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                        Text(
                            "$currencySymbol${JIMS_LEAD_RATE.format(2)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (checked) Teal600 else Slate300
                        )
                    }
                }
            }
        }
    }
}
