package lk.nibm.kd.hdse251f.wanderwise.ui.screens.journal

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.SectionCard
import lk.nibm.kd.hdse251f.wanderwise.util.ImageHelper
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditJournalScreen(
    tripId: Long,
    entryId: Long? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: JournalViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val entryTitle by viewModel.entryTitle.collectAsState()
    val entryText by viewModel.entryText.collectAsState()
    val entryMood by viewModel.entryMood.collectAsState()
    val entryLocationName by viewModel.entryLocationName.collectAsState()
    val entryImageUris by viewModel.entryImageUris.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = entryId != null && entryId > 0

    val moods = listOf("😊" to "Happy", "😍" to "Amazed", "😌" to "Relaxed", "🤔" to "Thoughtful", "😢" to "Sad", "🤩" to "Excited")

    // Camera state
    var cameraFile by remember { mutableStateOf<File?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoOptions by remember { mutableStateOf(false) }

    // Gallery picker — copies to internal storage
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        uris.forEach { uri ->
            val path = ImageHelper.copyToInternalStorage(context, uri)
            if (path != null) viewModel.addImageUri(path)
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraFile != null) {
            val path = ImageHelper.moveCameraFileToInternal(context, cameraFile!!)
            if (path != null) viewModel.addImageUri(path)
        }
        cameraFile = null
        cameraUri = null
    }

    // Camera permission
    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (file, uri) = ImageHelper.createCameraTempFile(context)
            cameraFile = file
            cameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.setTripId(tripId)
        if (isEdit) viewModel.loadEntry(entryId!!)
        else viewModel.clearEntryForm()
    }

    LaunchedEffect(saveState) {
        when (saveState) {
            is UiState.Success -> { viewModel.resetSaveState(); onSaved() }
            is UiState.Error -> { snackbarHostState.showSnackbar((saveState as UiState.Error).message); viewModel.resetSaveState() }
            else -> {}
        }
    }

    // Photo options bottom sheet
    if (showPhotoOptions) {
        ModalBottomSheet(onDismissRequest = { showPhotoOptions = false }) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 16.dp)) {
                Text("Add Photo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(20.dp))
                ListItem(
                    headlineContent = { Text("Take Photo", fontWeight = FontWeight.Medium) },
                    supportingContent = { Text("Capture with camera") },
                    leadingContent = {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = {
                        showPhotoOptions = false
                        cameraPermLauncher.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Camera")
                }
                Spacer(modifier = Modifier.height(12.dp))
                ListItem(
                    headlineContent = { Text("Choose from Gallery", fontWeight = FontWeight.Medium) },
                    supportingContent = { Text("Select up to 5 photos") },
                    leadingContent = {
                        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer) }
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = {
                        showPhotoOptions = false
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Gallery")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (isEdit) "Edit Entry" else "New Entry", fontWeight = FontWeight.Bold)
                        Text("Capture your memories 📸", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).animateContentSize()
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ── Mood & Title ──
            SectionCard(title = "✍️ Journal Entry", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = entryTitle, onValueChange = { viewModel.updateEntryTitle(it) },
                    label = { Text("Title") }, leadingIcon = { Icon(Icons.Default.Title, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text("How are you feeling?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(moods) { (emoji, label) ->
                        FilterChip(
                            selected = entryMood == emoji,
                            onClick = { viewModel.updateEntryMood(if (entryMood == emoji) null else emoji) },
                            label = { Text("$emoji $label") },
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = entryText, onValueChange = { viewModel.updateEntryText(it) },
                    label = { Text("Your thoughts... *") },
                    placeholder = { Text("What happened today? How did it make you feel?") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                    shape = RoundedCornerShape(12.dp), maxLines = 10
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Location ──
            SectionCard(title = "📍 Location", modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = entryLocationName, onValueChange = { viewModel.updateEntryLocationName(it) },
                    label = { Text("Where are you?") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                    placeholder = { Text("e.g. Sigiriya Rock Fortress") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Photos ──
            SectionCard(title = "📸 Photos", modifier = Modifier.padding(horizontal = 16.dp)) {
                if (entryImageUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(entryImageUris) { uriStr ->
                            Box {
                                val imageModel: Any = if (uriStr.startsWith("/")) File(uriStr) else uriStr
                                AsyncImage(
                                    model = imageModel, contentDescription = "Photo",
                                    modifier = Modifier.size(110.dp).clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                FilledIconButton(
                                    onClick = { viewModel.removeImageUri(uriStr) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(26.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedButton(
                    onClick = { showPhotoOptions = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Photos (Camera or Gallery)")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Save Button ──
            Button(
                onClick = { viewModel.saveEntry() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = saveState !is UiState.Loading && entryText.isNotBlank()
            ) {
                if (saveState is UiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(if (isEdit) Icons.Default.Save else Icons.Default.NoteAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEdit) "Update Entry" else "Save Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
