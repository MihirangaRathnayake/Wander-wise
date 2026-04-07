package lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.components.ConfirmationDialog
import lk.nibm.kd.hdse251f.wanderwise.ui.components.EmbeddedMap
import lk.nibm.kd.hdse251f.wanderwise.ui.components.LoadingIndicator
import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailsScreen(
    tripId: Long,
    onBack: () -> Unit,
    onEditTrip: () -> Unit,
    onViewJournal: () -> Unit,
    onViewItinerary: () -> Unit,
    onSearchPlaces: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: TripViewModel = hiltViewModel()
) {
    val tripDetail by viewModel.tripDetail.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(tripId) { viewModel.loadTrip(tripId) }

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Trip",
            message = "Are you sure you want to delete this trip? All itinerary items and journal entries will also be removed. This cannot be undone.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTrip(tripId)
                showDeleteDialog = false
                onDeleted()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trip Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEditTrip) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        when (val state = tripDetail) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(padding))
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val trip = state.data
                val distance = LocationUtils.haversineDistance(
                    LocationUtils.KANDY_LAT, LocationUtils.KANDY_LNG, trip.baseLat, trip.baseLng
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                        .animateContentSize()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(trip.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    if (trip.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(trip.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Info card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            DetailRow(Icons.Default.CalendarToday, "Start Date", trip.startDate)
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailRow(Icons.Default.CalendarToday, "End Date", trip.endDate)
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailRow(Icons.Default.LocationOn, "Base Location", "%.4f, %.4f".format(trip.baseLat, trip.baseLng))
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailRow(Icons.Default.SocialDistance, "Distance from you", LocationUtils.formatDistance(distance))
                            if (trip.totalBudget != null && trip.totalBudget > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                DetailRow(Icons.Default.AccountBalanceWallet, "Budget", "${trip.currency} %.2f".format(trip.totalBudget))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    // Map preview
                    Text("📍 Trip Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    EmbeddedMap(
                        lat = trip.baseLat,
                        lng = trip.baseLng,
                        zoom = 12,
                        markerTitle = trip.title,
                        height = 180.dp,
                        interactive = false,
                        showViewOnMapButton = true
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons
                    Text("Plan & Explore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Itinerary button
                    Card(
                        onClick = onViewItinerary,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ViewTimeline, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Day-by-Day Itinerary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Plan activities, restaurants & transport", style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Journal button
                    Card(
                        onClick = onViewJournal,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Travel Journal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Log thoughts, photos & memories", style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Places button
                    Card(
                        onClick = onSearchPlaces,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Discover Places", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Search & add places to visit", style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}
