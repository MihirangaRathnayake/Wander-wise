package lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTripScreen(
    tripId: Long,
    onTripUpdated: () -> Unit,
    onBack: () -> Unit,
    viewModel: TripViewModel = hiltViewModel()
) {
    val saveState by viewModel.saveState.collectAsState()
    val tripDetail by viewModel.tripDetail.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val baseLat by viewModel.baseLat.collectAsState()
    val baseLng by viewModel.baseLng.collectAsState()
    val budget by viewModel.budget.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(tripId) { viewModel.loadTrip(tripId) }

    LaunchedEffect(saveState) {
        when (saveState) {
            is UiState.Success -> { viewModel.resetSaveState(); onTripUpdated() }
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
                        Text("Edit Trip", fontWeight = FontWeight.Bold)
                        Text("Update your trip details ✏️", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        when (tripDetail) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(padding))
            is UiState.Error -> { Text((tripDetail as UiState.Error).message, modifier = Modifier.padding(padding).padding(24.dp), color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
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

                    // ── Section 2: Dates ──
                    SectionCard(title = "📅 Travel Dates", modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DatePickerField(label = "Start Date", selectedDate = startDate, onDateSelected = { viewModel.updateStartDate(it) }, modifier = Modifier.weight(1f))
                            DatePickerField(label = "End Date", selectedDate = endDate, onDateSelected = { viewModel.updateEndDate(it) }, modifier = Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ── Section 3: Location ──
                    SectionCard(title = "📍 Base Location", modifier = Modifier.padding(horizontal = 16.dp)) {
                        LocationPickerField(
                            selectedLat = baseLat,
                            selectedLng = baseLng,
                            onLocationSelected = { lat, lng -> viewModel.updateBaseLat(lat); viewModel.updateBaseLng(lng) }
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
                        onClick = { viewModel.saveTrip(existingId = tripId) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = saveState !is UiState.Loading && title.isNotBlank()
                    ) {
                        if (saveState is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Update Trip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
            else -> {}
        }
    }
}
