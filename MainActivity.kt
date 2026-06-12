package com.pristineproperties.quotecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pristineproperties.quotecalculator.data.*
import com.pristineproperties.quotecalculator.ui.screens.*
import com.pristineproperties.quotecalculator.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                QuoteApp()
            }
        }
    }
}

@Composable
fun QuoteApp(vm: QuoteViewModel = viewModel()) {
    val loadState by vm.loadState.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when (val state = loadState) {
        is SettingsLoadState.Loading -> LoadingScreen()
        is SettingsLoadState.Error -> ErrorScreen(state.message, onRetry = vm::retryLoad)
        is SettingsLoadState.Success -> {
            val settings = state.settings
            MainScreen(
                uiState = uiState,
                settings = settings,
                roomCounts = vm.roomCounts(uiState),
                onCategoryChange = vm::setActiveCategory,
                onAddRoom = { vm.addRoom(uiState.activeCategory) },
                onRemoveRoom = { vm.removeRoom(uiState.activeCategory, it) },
                onUpdateRoom = { id, name, len, wid -> vm.updateRoom(uiState.activeCategory, id, name, len, wid) },
                onAddHallway = vm::addHallway,
                onRemoveHallway = vm::removeHallway,
                onHallwayNameChange = vm::updateHallwayName,
                onToggleHallwaySize = vm::toggleHallwaySize,
                onStairCountChange = vm::setStairCount,
                onJimsLeadToggle = vm::setJimsLead,
                onOpenSettings = vm::openSettings,
                onCloseSettings = vm::closeSettings,
                onSaveSettings = vm::saveSettings,
                onReset = vm::reset
            )
        }
    }
}

// ── Loading ───────────────────────────────────────────────────────────────────

@Composable
fun LoadingScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Slate100),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = Teal500, modifier = Modifier.size(36.dp))
            Text("Loading calculator…", style = MaterialTheme.typography.bodyMedium, color = Slate500)
        }
    }
}

// ── Error ─────────────────────────────────────────────────────────────────────

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Slate100)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(shape = RoundedCornerShape(20.dp), shadowElevation = 4.dp, color = White) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(36.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = Slate600)
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal600)
                ) { Text("Retry") }
            }
        }
    }
}

// ── Main screen ───────────────────────────────────────────────────────────────

@Composable
fun MainScreen(
    uiState: QuoteUiState,
    settings: PricingSettings,
    roomCounts: Map<RoomCategory, Int>,
    onCategoryChange: (RoomCategory) -> Unit,
    onAddRoom: () -> Unit,
    onRemoveRoom: (String) -> Unit,
    onUpdateRoom: (String, String?, String?, String?) -> Unit,
    onAddHallway: () -> Unit,
    onRemoveHallway: (String) -> Unit,
    onHallwayNameChange: (String, String) -> Unit,
    onToggleHallwaySize: (String, HallwaySize) -> Unit,
    onStairCountChange: (Int) -> Unit,
    onJimsLeadToggle: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onSaveSettings: (PricingSettings) -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate100)
            .systemBarsPadding()
    ) {
        // Header
        AppHeader(
            currencySymbol = settings.currencySymbol,
            pricePerSqm = settings.pricePerSqm,
            minimumCharge = settings.minimumCharge,
            onSettingsClick = onOpenSettings
        )

        // Category tabs
        CategoryTabs(
            activeCategory = uiState.activeCategory,
            roomCounts = roomCounts,
            onSelect = onCategoryChange
        )

        // Content
        Box(modifier = Modifier.weight(1f)) {
            when (uiState.activeCategory) {
                RoomCategory.BEDROOMS -> RoomsScreen(
                    category = RoomCategory.BEDROOMS,
                    rooms = uiState.bedrooms,
                    pricePerSqm = settings.pricePerSqm,
                    currencySymbol = settings.currencySymbol,
                    onAdd = onAddRoom,
                    onRemove = onRemoveRoom,
                    onUpdate = onUpdateRoom
                )
                RoomCategory.LOUNGE -> RoomsScreen(
                    category = RoomCategory.LOUNGE,
                    rooms = uiState.lounges,
                    pricePerSqm = settings.pricePerSqm,
                    currencySymbol = settings.currencySymbol,
                    onAdd = onAddRoom,
                    onRemove = onRemoveRoom,
                    onUpdate = onUpdateRoom
                )
                RoomCategory.HALLWAY -> HallwayScreen(
                    entries = uiState.hallwayEntries,
                    currencySymbol = settings.currencySymbol,
                    onAdd = onAddHallway,
                    onRemove = onRemoveHallway,
                    onNameChange = onHallwayNameChange,
                    onToggleSize = onToggleHallwaySize
                )
                RoomCategory.STAIRS -> StairsScreen(
                    stepCount = uiState.stairStepCount,
                    currencySymbol = settings.currencySymbol,
                    onChange = onStairCountChange
                )
                RoomCategory.JIMSLEAD -> JimsLeadScreen(
                    checked = uiState.jimsLeadChecked,
                    currencySymbol = settings.currencySymbol,
                    onToggle = onJimsLeadToggle
                )
            }
        }

        // Summary
        SummarySection(
            bedrooms = uiState.bedrooms,
            lounges = uiState.lounges,
            hallwayEntries = uiState.hallwayEntries,
            stairStepCount = uiState.stairStepCount,
            settings = settings,
            jimsLeadChecked = uiState.jimsLeadChecked,
            onReset = onReset
        )
    }

    // Settings dialog overlay
    if (uiState.showSettings) {
        SettingsDialog(
            settings = settings,
            saveState = uiState.saveState,
            onDismiss = onCloseSettings,
            onSave = onSaveSettings
        )
    }
}

// ── App Header ────────────────────────────────────────────────────────────────

@Composable
fun AppHeader(
    currencySymbol: String,
    pricePerSqm: Double,
    minimumCharge: Double,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Teal800, Teal600))
            )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.LocalLaundryService, contentDescription = null, tint = White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column {
                        Text(
                            "Pristine Properties Ballarat",
                            color = White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Carpet Cleaning Quote System",
                            color = Teal200,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = White)
                }
            }

            // Rate bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Teal50.copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Rate:", color = Teal200, fontSize = 11.sp)
                Text(
                    buildString {
                        append("$currencySymbol${pricePerSqm.format(2)} / m²")
                        if (minimumCharge > 0) append("  ·  min. $currencySymbol${minimumCharge.format(2)}")
                    },
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// ── Category Tabs ─────────────────────────────────────────────────────────────

data class TabItem(val category: RoomCategory, val label: String, val icon: ImageVector)

val TAB_ITEMS = listOf(
    TabItem(RoomCategory.BEDROOMS, "Bedrooms", Icons.Default.Bed),
    TabItem(RoomCategory.LOUNGE, "Lounge", Icons.Default.Weekend),
    TabItem(RoomCategory.HALLWAY, "Hallway", Icons.Default.MeetingRoom),
    TabItem(RoomCategory.STAIRS, "Stairs", Icons.Default.Stairs),
    TabItem(RoomCategory.JIMSLEAD, "Jim's Lead", Icons.Default.Star)
)

@Composable
fun CategoryTabs(
    activeCategory: RoomCategory,
    roomCounts: Map<RoomCategory, Int>,
    onSelect: (RoomCategory) -> Unit
) {
    Surface(
        color = White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TAB_ITEMS.forEach { tab ->
                val isActive = tab.category == activeCategory
                val count = roomCounts[tab.category] ?: 0

                Surface(
                    onClick = { onSelect(tab.category) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isActive) Teal600 else Color.Transparent,
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isActive) White else Slate500,
                                modifier = Modifier.size(18.dp)
                            )
                            if (count > 0) {
                                Surface(
                                    color = if (isActive) White else Teal500,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-3).dp)
                                        .size(14.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            count.toString(),
                                            fontSize = 8.sp,
                                            color = if (isActive) Teal600 else White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            tab.label,
                            fontSize = 9.sp,
                            color = if (isActive) White else Slate500,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
