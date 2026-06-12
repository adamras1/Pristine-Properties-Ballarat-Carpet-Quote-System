package com.pristineproperties.quotecalculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pristineproperties.quotecalculator.data.STAIRS_RATE_PER_STEP
import com.pristineproperties.quotecalculator.ui.theme.*

@Composable
fun StairsScreen(
    stepCount: Int,
    currencySymbol: String,
    onChange: (Int) -> Unit
) {
    val total = stepCount * STAIRS_RATE_PER_STEP
    val hasSteps = stepCount > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 2.dp,
            color = White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Number of Steps",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate700
                    )
                    Text(
                        "$currencySymbol${STAIRS_RATE_PER_STEP.format(2)} per step",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                    Text(
                        "Tip: no. of steps × step width × step depth",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StepButton(
                        icon = { Icon(Icons.Default.Remove, contentDescription = "Decrease") },
                        onClick = { onChange(maxOf(0, stepCount - 1)) }
                    )

                    OutlinedTextField(
                        value = if (stepCount == 0) "" else stepCount.toString(),
                        onValueChange = { v ->
                            val n = v.toIntOrNull()
                            if (n != null && n >= 0) onChange(n) else if (v.isEmpty()) onChange(0)
                        },
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                        singleLine = true,
                        placeholder = {
                            Text(
                                "0",
                                style = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                                modifier = Modifier.fillMaxWidth(),
                                color = Slate300
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Teal500,
                            unfocusedBorderColor = Slate200,
                            focusedContainerColor = White,
                            unfocusedContainerColor = White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    StepButton(
                        icon = { Icon(Icons.Default.Add, contentDescription = "Increase") },
                        onClick = { onChange(stepCount + 1) }
                    )
                }

                // Summary row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (hasSteps) Teal50 else Slate50)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Steps", style = MaterialTheme.typography.labelSmall, color = Slate400)
                        Text(
                            "$stepCount",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (hasSteps) Teal700 else Slate300
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total", style = MaterialTheme.typography.labelSmall, color = Slate400)
                        Text(
                            "$currencySymbol${total.format(2)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (hasSteps) Teal600 else Slate300
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepButton(
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = White,
        border = ButtonDefaults.outlinedButtonBorder,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { icon() }
    }
}
