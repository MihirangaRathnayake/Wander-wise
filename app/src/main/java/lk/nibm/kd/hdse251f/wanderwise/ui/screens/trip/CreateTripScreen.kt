package lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.components.EmbeddedMap
import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    onTripCreated: () -> Unit,
    onBack: () -> Unit,
    viewModel: TripViewModel = hiltViewModel()
) {
    val saveState by viewModel.saveState.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val baseLat by viewModel.baseLat.collectAsState()
    val baseLng by viewModel.baseLng.collectAsState()
    val budget by viewModel.budget.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.clearForm() }

    LaunchedEffect(saveState) {
        when (saveState) {
            is UiState.Success -> { viewModel.resetSaveState(); onTripCreated() }
            is UiState.Error -> { snackbarHostState.showSnackbar((saveState as UiState.Error).message); viewModel.resetSaveState() }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Create Trip", fontWeight = FontWeight.Bold)
                        Text("Plan your next adventure ✈️", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .animateContentSize()
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ── Section 1: Basic Info ──
            SectionCard(title = "📝 Trip Info", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { viewModel.updateTitle(it) },
                    label = { Text("Trip Title *") },
                    leadingIcon = { Icon(Icons.Default.FlightTakeoff, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description, onValueChange = { viewModel.updateDescription(it) },
                    label = { Text("Description") },
                    placeholder = { Text("What's this trip about?") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                    shape = RoundedCornerShape(12.dp), maxLines = 4
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 2: Dates (DatePicker) ──
            SectionCard(title = "📅 Travel Dates", modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DatePickerField(
                        label = "Start Date",
                        selectedDate = startDate,
                        onDateSelected = { viewModel.updateStartDate(it) },
                        modifier = Modifier.weight(1f)
                    )
                    DatePickerField(
                        label = "End Date",
                        selectedDate = endDate,
                        onDateSelected = { viewModel.updateEndDate(it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (startDate.isNotBlank() && endDate.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val days = calculateDaysBetween(startDate, endDate)
                    if (days != null && days >= 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🗓️ ${days + 1} day${if (days > 0) "s" else ""} trip",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 3: Location Picker ──
            SectionCard(title = "📍 Base Location", modifier = Modifier.padding(horizontal = 16.dp)) {
                LocationPickerField(
                    selectedLat = baseLat,
                    selectedLng = baseLng,
                    onLocationSelected = { lat, lng ->
                        viewModel.updateBaseLat(lat)
                        viewModel.updateBaseLng(lng)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 4: Budget ──
            SectionCard(title = "💰 Budget", modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = budget, onValueChange = { viewModel.updateBudget(it) },
                        label = { Text("Amount") },
                        leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        modifier = Modifier.weight(2f), shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                    )
                    OutlinedTextField(
                        value = currency, onValueChange = { viewModel.updateCurrency(it) },
                        label = { Text("Currency") },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Save Button ──
            Button(
                onClick = { viewModel.saveTrip() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = saveState !is UiState.Loading && title.isNotBlank()
            ) {
                if (saveState is UiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.FlightTakeoff, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Trip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── Reusable section card ──
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

// ── Date Picker Field ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = parseToMillis(selectedDate)
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        onDateSelected(sdf.format(Date(millis)))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDatePicker = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = if (selectedDate.isNotBlank()) formatDateDisplay(selectedDate) else "Tap to select",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selectedDate.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                    color = if (selectedDate.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Location Picker Field ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerField(
    selectedLat: String,
    selectedLng: String,
    onLocationSelected: (String, String) -> Unit
) {
    var showLocationSheet by remember { mutableStateOf(false) }
    var useCustom by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Find matching location name
    val selectedLocationName = remember(selectedLat, selectedLng) {
        val lat = selectedLat.toDoubleOrNull() ?: 0.0
        val lng = selectedLng.toDoubleOrNull() ?: 0.0
        LocationUtils.POPULAR_LOCATIONS.find {
            "%.4f".format(it.lat) == "%.4f".format(lat) && "%.4f".format(it.lng) == "%.4f".format(lng)
        }?.name
    }

    // Static map preview
    val lat = selectedLat.toDoubleOrNull() ?: LocationUtils.KANDY_LAT
    val lng = selectedLng.toDoubleOrNull() ?: LocationUtils.KANDY_LNG
    EmbeddedMap(
        lat = lat, lng = lng,
        zoom = 11,
        markerTitle = selectedLocationName ?: "Selected",
        height = 160.dp,
        interactive = false
    )
    Spacer(modifier = Modifier.height(12.dp))

    // Picker display card
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().clickable { showLocationSheet = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedLocationName ?: "Select a location",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$selectedLat, $selectedLng",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    // Bottom sheet for location selection
    if (showLocationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false; useCustom = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Choose Location", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                // Search
                OutlinedTextField(
                    value = searchQuery, onValueChange = { searchQuery = it },
                    placeholder = { Text("Search locations...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Toggle custom coordinates
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { useCustom = !useCustom }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.EditLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Enter custom coordinates", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Switch(checked = useCustom, onCheckedChange = { useCustom = it })
                }

                if (useCustom) {
                    Spacer(modifier = Modifier.height(8.dp))
                    var customLat by remember { mutableStateOf(selectedLat) }
                    var customLng by remember { mutableStateOf(selectedLng) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = customLat, onValueChange = { customLat = it }, label = { Text("Latitude") },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                        )
                        OutlinedTextField(
                            value = customLng, onValueChange = { customLng = it }, label = { Text("Longitude") },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onLocationSelected(customLat, customLng)
                            showLocationSheet = false
                            useCustom = false
                        },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    ) { Text("Apply Custom Location") }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    val filteredLocations = LocationUtils.POPULAR_LOCATIONS.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                    }
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 350.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredLocations) { loc ->
                            val isSelected = "%.4f".format(loc.lat) == "%.4f".format(selectedLat.toDoubleOrNull() ?: 0.0) &&
                                    "%.4f".format(loc.lng) == "%.4f".format(selectedLng.toDoubleOrNull() ?: 0.0)
                            ListItem(
                                headlineContent = { Text(loc.name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                supportingContent = { Text("${loc.lat}, ${loc.lng}", style = MaterialTheme.typography.bodySmall) },
                                leadingContent = {
                                    Surface(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                },
                                trailingContent = {
                                    if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                modifier = Modifier
                                    .clickable {
                                        onLocationSelected(loc.lat.toString(), loc.lng.toString())
                                        showLocationSheet = false
                                    }
                                    .then(
                                        if (isSelected) Modifier else Modifier
                                    )
                            )
                            if (loc != filteredLocations.last()) {
                                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Helper functions ──
private fun parseToMillis(dateStr: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.parse(dateStr)?.time
    } catch (_: Exception) { null }
}

private fun formatDateDisplay(dateStr: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        input.timeZone = TimeZone.getTimeZone("UTC")
        val output = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = input.parse(dateStr)
        date?.let { output.format(it) } ?: dateStr
    } catch (_: Exception) { dateStr }
}

private fun calculateDaysBetween(start: String, end: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val s = sdf.parse(start)
        val e = sdf.parse(end)
        if (s != null && e != null) (e.time - s.time) / (1000 * 60 * 60 * 24) else null
    } catch (_: Exception) { null }
}
