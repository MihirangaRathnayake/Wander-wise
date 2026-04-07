package lk.nibm.kd.hdse251f.wanderwise.ui.screens.place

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
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.LocationPickerField
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlaceScreen(
    placeId: Long? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlaceViewModel = hiltViewModel()
) {
    val saveState by viewModel.saveState.collectAsState()
    val name by viewModel.name.collectAsState()
    val description by viewModel.description.collectAsState()
    val lat by viewModel.lat.collectAsState()
    val lng by viewModel.lng.collectAsState()
    val category by viewModel.category.collectAsState()
    val address by viewModel.address.collectAsState()
    val openingTime by viewModel.openingTime.collectAsState()
    val closingTime by viewModel.closingTime.collectAsState()
    val safetyInfo by viewModel.safetyInfo.collectAsState()
    val localPhrases by viewModel.localPhrases.collectAsState()
    val dressCode by viewModel.dressCode.collectAsState()
    val transportInfo by viewModel.transportInfo.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = placeId != null && placeId > 0

    LaunchedEffect(placeId) {
        if (isEdit) viewModel.loadPlace(placeId!!)
        else viewModel.clearForm()
    }

    LaunchedEffect(saveState) {
        when (saveState) {
            is UiState.Success -> { viewModel.resetSaveState(); onSaved() }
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
                        Text(if (isEdit) "Edit Place" else "Add Place", fontWeight = FontWeight.Bold)
                        Text(
                            if (isEdit) "Update place details" else "Share a place you've discovered 📍",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
            SectionCard(title = "📝 Basic Info", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { viewModel.updateName(it) },
                    label = { Text("Place Name *") },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description, onValueChange = { viewModel.updateDescription(it) },
                    label = { Text("Description") },
                    placeholder = { Text("What makes this place special?") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                    shape = RoundedCornerShape(12.dp), maxLines = 4
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Category dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = category, onValueChange = {}, readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        PlaceViewModel.CATEGORIES.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = { viewModel.updateCategory(cat); expanded = false }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 2: Location ──
            SectionCard(title = "📍 Location", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = address, onValueChange = { viewModel.updateAddress(it) },
                    label = { Text("Address") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                    placeholder = { Text("e.g. Main Street, Kandy") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                LocationPickerField(
                    selectedLat = lat,
                    selectedLng = lng,
                    onLocationSelected = { newLat, newLng ->
                        viewModel.updateLat(newLat)
                        viewModel.updateLng(newLng)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 3: Hours & Access ──
            SectionCard(title = "🕐 Hours & Access", modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = openingTime, onValueChange = { viewModel.updateOpeningTime(it) },
                        label = { Text("Opens") },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("9:00 AM") }, singleLine = true
                    )
                    OutlinedTextField(
                        value = closingTime, onValueChange = { viewModel.updateClosingTime(it) },
                        label = { Text("Closes") },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("5:00 PM") }, singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = transportInfo, onValueChange = { viewModel.updateTransportInfo(it) },
                    label = { Text("How to get there") },
                    leadingIcon = { Icon(Icons.Default.DirectionsBus, contentDescription = null) },
                    placeholder = { Text("Bus, train, tuk-tuk details...") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Section 4: Traveler Tips ──
            SectionCard(title = "💡 Traveler Tips", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = safetyInfo, onValueChange = { viewModel.updateSafetyInfo(it) },
                    label = { Text("Safety Tips") },
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                    placeholder = { Text("Any safety tips for visitors?") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), maxLines = 3
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = dressCode, onValueChange = { viewModel.updateDressCode(it) },
                    label = { Text("Dress Code") },
                    leadingIcon = { Icon(Icons.Default.Checkroom, contentDescription = null) },
                    placeholder = { Text("e.g. Cover shoulders & knees") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = localPhrases, onValueChange = { viewModel.updateLocalPhrases(it) },
                    label = { Text("Useful Local Phrases") },
                    leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                    placeholder = { Text("e.g. Ayubowan = Hello") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Save Button ──
            Button(
                onClick = { viewModel.savePlace(existingId = if (isEdit) placeId else null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = saveState !is UiState.Loading && name.isNotBlank()
            ) {
                if (saveState is UiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(if (isEdit) Icons.Default.Save else Icons.Default.AddLocationAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEdit) "Update Place" else "Add Place",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
