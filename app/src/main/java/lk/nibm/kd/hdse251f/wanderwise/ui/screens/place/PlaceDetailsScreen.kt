package lk.nibm.kd.hdse251f.wanderwise.ui.screens.place

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import lk.nibm.kd.hdse251f.wanderwise.data.local.Review
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.components.ConfirmationDialog
import lk.nibm.kd.hdse251f.wanderwise.ui.components.EmbeddedMap
import lk.nibm.kd.hdse251f.wanderwise.ui.components.LoadingIndicator
import lk.nibm.kd.hdse251f.wanderwise.ui.components.RatingBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailsScreen(
    placeId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onReview: () -> Unit,
    viewModel: PlaceViewModel = hiltViewModel(),
    reviewViewModel: ReviewViewModel = hiltViewModel()
) {
    val placeDetail by viewModel.placeDetail.collectAsState()
    val reviews by reviewViewModel.reviews.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(placeId) {
        viewModel.loadPlace(placeId)
        reviewViewModel.setPlaceId(placeId)
    }

    if (showDeleteDialog && placeDetail is UiState.Success) {
        ConfirmationDialog(
            title = "Delete Place",
            message = "Are you sure you want to delete this place? All reviews will also be removed.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deletePlace((placeDetail as UiState.Success).data)
                showDeleteDialog = false
                onBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Place Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onReview,
                icon = { Icon(Icons.Default.RateReview, contentDescription = null) },
                text = { Text("Write Review") },
                containerColor = MaterialTheme.colorScheme.tertiary
            )
        }
    ) { padding ->
        when (val state = placeDetail) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(padding))
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val place = state.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero image
                    if (place.imageUri != null) {
                        item {
                            AsyncImage(
                                model = place.imageUri,
                                contentDescription = place.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // Header
                    item {
                        Text(place.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(onClick = {}, label = { Text(place.category) }, shape = RoundedCornerShape(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            RatingBar(rating = place.averageRating, starSize = 20.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("(${place.reviewCount})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (place.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(place.description, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    // Info Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (place.address.isNotBlank()) InfoRow(Icons.Default.LocationOn, "Address", place.address)
                                if (place.openingTime != null || place.closingTime != null)
                                    InfoRow(Icons.Default.Schedule, "Hours", "${place.openingTime ?: "?"} – ${place.closingTime ?: "?"}")
                                if (place.transportInfo != null) InfoRow(Icons.Default.DirectionsBus, "Transport", place.transportInfo)
                                if (place.safetyInfo != null) InfoRow(Icons.Default.Shield, "Safety", place.safetyInfo)
                                if (place.dressCode != null) InfoRow(Icons.Default.Checkroom, "Dress Code", place.dressCode)
                                if (place.localPhrases != null) InfoRow(Icons.Default.Translate, "Local Phrases", place.localPhrases)
                            }
                        }
                    }

                    // Map
                    item {
                        Text("📍 Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        EmbeddedMap(
                            lat = place.lat,
                            lng = place.lng,
                            zoom = 14,
                            markerTitle = place.name,
                            height = 180.dp,
                            interactive = false,
                            showViewOnMapButton = true
                        )
                    }

                    // Reviews section
                    item {
                        Text("Reviews", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    }

                    if (reviews.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    "No reviews yet. Be the first to review!",
                                    modifier = Modifier.padding(24.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(reviews, key = { it.id }) { review ->
                            ReviewCard(review = review)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(review.userEmail, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(review.dateTime.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            RatingBar(rating = review.rating, starSize = 16.dp)
            if (review.comment.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(review.comment, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

