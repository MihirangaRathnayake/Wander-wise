package lk.nibm.kd.hdse251f.wanderwise.ui.screens.itinerary

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.nibm.kd.hdse251f.wanderwise.data.local.ItineraryItem
import lk.nibm.kd.hdse251f.wanderwise.data.local.Place
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.components.ConfirmationDialog
import lk.nibm.kd.hdse251f.wanderwise.ui.components.EmbeddedMap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryScreen(
    tripId: Long,
    onBack: () -> Unit,
    viewModel: ItineraryViewModel = hiltViewModel()
) {
    val days by viewModel.days.collectAsState()
    val selectedDayId by viewModel.selectedDayId.collectAsState()
    val currentDayItems by viewModel.currentDayItems.collectAsState()
    val totalCost by viewModel.totalCost.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val placeToShow by viewModel.placeToShow.collectAsState()
    val availablePlaces by viewModel.availablePlaces.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<ItineraryItem?>(null) }

    LaunchedEffect(tripId) { viewModel.setTripId(tripId) }

    LaunchedEffect(saveState) {
        when (saveState) {
            is UiState.Success -> { snackbarHostState.showSnackbar("Item added! ✅"); viewModel.resetSaveState(); showAddSheet = false }
            is UiState.Error -> { snackbarHostState.showSnackbar((saveState as UiState.Error).message); viewModel.resetSaveState() }
            else -> {}
        }
    }

    itemToDelete?.let { item ->
        ConfirmationDialog(
            title = "Delete Item",
            message = "Remove \"${item.title}\" from the itinerary?",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = { viewModel.deleteItem(item); itemToDelete = null },
            onDismiss = { itemToDelete = null }
        )
    }

    // Location Dialog
    placeToShow?.let { place ->
        LocationDialog(
            place = place,
            onDismiss = { viewModel.clearPlaceToShow() }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Itinerary", fontWeight = FontWeight.Bold)
                        if (totalCost > 0) {
                            Text(
                                "Total: %.2f".format(totalCost),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Item") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Day tabs
            if (days.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(days, key = { it.id }) { day ->
                        FilterChip(
                            selected = day.id == selectedDayId,
                            onClick = { viewModel.selectDay(day.id) },
                            label = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Day ${day.dayNumber}", fontWeight = FontWeight.Bold)
                                    Text(day.date, style = MaterialTheme.typography.labelSmall)
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            HorizontalDivider()

            if (currentDayItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📋", style = MaterialTheme.typography.displayMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No items for this day", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Tap + to add activities!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(currentDayItems, key = { it.id }) { item ->
                        ItineraryItemCard(
                            item = item,
                            availablePlaces = availablePlaces,
                            onDelete = { itemToDelete = item },
                            onShowLocation = { viewModel.showLocationForItem(item) },
                            modifier = Modifier.animateItem()
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Add Item Bottom Sheet
    if (showAddSheet) {
        AddItemSheet(
            viewModel = viewModel,
            onDismiss = { showAddSheet = false; viewModel.clearItemForm() }
        )
    }
}

@Composable
private fun LocationDialog(
    place: Place,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "📍 ${place.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                EmbeddedMap(
                    lat = place.lat,
                    lng = place.lng,
                    zoom = 15,
                    markerTitle = place.name,
                    height = 200.dp,
                    interactive = true
                )
                if (place.address.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            place.address,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun ItineraryItemCard(
    item: ItineraryItem,
    availablePlaces: List<Place>,
    onDelete: () -> Unit,
    onShowLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeColor = when (item.type) {
        "MUST_SEE" -> Color(0xFFE53935)
        "RESTAURANT" -> Color(0xFFFF9800)
        "TRANSPORT" -> Color(0xFF2196F3)
        "OPTIONAL" -> Color(0xFF9E9E9E)
        else -> Color(0xFF4CAF50)
    }

    // Get linked place name
    val linkedPlace = remember(item.placeId, availablePlaces) {
        item.placeId?.let { id -> availablePlaces.find { it.id == id } }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            // Type badge
            Surface(
                color = typeColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = item.type.replace("_", " "),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = typeColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                // Show linked place with location button
                if (linkedPlace != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onShowLocation() }
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "View Location",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            linkedPlace.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "(tap to view)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (item.startTime != null || item.endTime != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${item.startTime ?: "?"} – ${item.endTime ?: "?"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.estimatedCost != null && item.estimatedCost > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Cost: %.2f".format(item.estimatedCost),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddItemSheet(
    viewModel: ItineraryViewModel,
    onDismiss: () -> Unit
) {
    val itemTitle by viewModel.itemTitle.collectAsState()
    val itemType by viewModel.itemType.collectAsState()
    val itemStartTime by viewModel.itemStartTime.collectAsState()
    val itemEndTime by viewModel.itemEndTime.collectAsState()
    val itemCost by viewModel.itemCost.collectAsState()
    val itemNotes by viewModel.itemNotes.collectAsState()
    val selectedPlaceId by viewModel.selectedPlaceId.collectAsState()
    val availablePlaces by viewModel.availablePlaces.collectAsState()

    var showPlaceDropdown by remember { mutableStateOf(false) }
    val selectedPlace = remember(selectedPlaceId, availablePlaces) {
        selectedPlaceId?.let { id -> availablePlaces.find { it.id == id } }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Add Activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(value = itemTitle, onValueChange = { viewModel.updateItemTitle(it) }, label = { Text("Activity Title *") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(modifier = Modifier.height(12.dp))

            // Type chips
            Text("Type", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ItineraryViewModel.ITEM_TYPES) { type ->
                    FilterChip(
                        selected = itemType == type,
                        onClick = { viewModel.updateItemType(type) },
                        label = { Text(type.replace("_", " "), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Place Selection
            Text("Link to Place (optional)", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = showPlaceDropdown,
                onExpandedChange = { showPlaceDropdown = it }
            ) {
                OutlinedTextField(
                    value = selectedPlace?.name ?: "Select a place...",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        Row {
                            if (selectedPlaceId != null) {
                                IconButton(onClick = { viewModel.updateSelectedPlaceId(null) }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPlaceDropdown)
                        }
                    },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors()
                )
                ExposedDropdownMenu(
                    expanded = showPlaceDropdown,
                    onDismissRequest = { showPlaceDropdown = false }
                ) {
                    if (availablePlaces.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No places available") },
                            onClick = { showPlaceDropdown = false },
                            enabled = false
                        )
                    } else {
                        availablePlaces.forEach { place ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(place.name, fontWeight = FontWeight.Medium)
                                        Text(place.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    viewModel.updateSelectedPlaceId(place.id)
                                    // Auto-fill title if empty
                                    if (itemTitle.isBlank()) {
                                        viewModel.updateItemTitle(place.name)
                                    }
                                    showPlaceDropdown = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = itemStartTime, onValueChange = { viewModel.updateItemStartTime(it) }, label = { Text("Start") },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), placeholder = { Text("09:00") }, singleLine = true)
                OutlinedTextField(value = itemEndTime, onValueChange = { viewModel.updateItemEndTime(it) }, label = { Text("End") },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), placeholder = { Text("11:00") }, singleLine = true)
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(value = itemCost, onValueChange = { viewModel.updateItemCost(it) }, label = { Text("Estimated Cost") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(value = itemNotes, onValueChange = { viewModel.updateItemNotes(it) }, label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), maxLines = 3)
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.addItem() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = itemTitle.isNotBlank()
            ) {
                Text("Add to Itinerary", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
