package lk.nibm.kd.hdse251f.wanderwise.ui.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.JournalEntry
import lk.nibm.kd.hdse251f.wanderwise.data.repository.JournalRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class JournalViewModel @Inject constructor(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _tripId = MutableStateFlow(0L)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val entries: StateFlow<List<JournalEntry>> = combine(_tripId, _searchQuery) { id, query ->
        Pair(id, query)
    }.flatMapLatest { (id, query) ->
        if (id <= 0) flowOf(emptyList())
        else if (query.isNotBlank()) journalRepository.searchEntries(id, query)
        else journalRepository.getEntriesByTrip(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    // Form fields for add/edit
    private val _entryTitle = MutableStateFlow("")
    val entryTitle: StateFlow<String> = _entryTitle.asStateFlow()
    private val _entryText = MutableStateFlow("")
    val entryText: StateFlow<String> = _entryText.asStateFlow()
    private val _entryMood = MutableStateFlow<String?>(null)
    val entryMood: StateFlow<String?> = _entryMood.asStateFlow()
    private val _entryLocationName = MutableStateFlow("")
    val entryLocationName: StateFlow<String> = _entryLocationName.asStateFlow()
    private val _entryImageUris = MutableStateFlow<List<String>>(emptyList())
    val entryImageUris: StateFlow<List<String>> = _entryImageUris.asStateFlow()

    private val _editingEntryId = MutableStateFlow<Long?>(null)

    fun setTripId(tripId: Long) { _tripId.value = tripId }
    fun updateSearchQuery(q: String) { _searchQuery.value = q }
    fun updateEntryTitle(v: String) { _entryTitle.value = v }
    fun updateEntryText(v: String) { _entryText.value = v }
    fun updateEntryMood(v: String?) { _entryMood.value = v }
    fun updateEntryLocationName(v: String) { _entryLocationName.value = v }
    fun addImageUri(uri: String) { _entryImageUris.value = _entryImageUris.value + uri }
    fun removeImageUri(uri: String) { _entryImageUris.value = _entryImageUris.value - uri }

    fun loadEntry(entryId: Long) {
        viewModelScope.launch {
            val entry = journalRepository.getEntryById(entryId)
            if (entry != null) {
                _editingEntryId.value = entry.id
                _entryTitle.value = entry.title
                _entryText.value = entry.text
                _entryMood.value = entry.mood
                _entryLocationName.value = entry.locationName ?: ""
                _entryImageUris.value = entry.imageUris.split(",").filter { it.isNotBlank() }
            }
        }
    }

    fun saveEntry(lat: Double = LocationUtils.KANDY_LAT, lng: Double = LocationUtils.KANDY_LNG) {
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val entry = JournalEntry(
                    id = _editingEntryId.value ?: 0,
                    tripId = _tripId.value,
                    title = _entryTitle.value.trim(),
                    dateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    text = _entryText.value.trim(),
                    mood = _entryMood.value,
                    imageUris = _entryImageUris.value.joinToString(","),
                    locationName = _entryLocationName.value.trim().ifBlank { null },
                    lat = lat,
                    lng = lng
                )
                if (_editingEntryId.value != null) {
                    journalRepository.updateEntry(entry)
                    _saveState.value = UiState.Success(_editingEntryId.value!!)
                } else {
                    val id = journalRepository.insertEntry(entry)
                    _saveState.value = UiState.Success(id)
                }
                clearEntryForm()
            } catch (e: Exception) {
                _saveState.value = UiState.Error(e.message ?: "Failed to save entry")
            }
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch { journalRepository.deleteEntry(entry) }
    }

    fun clearEntryForm() {
        _editingEntryId.value = null
        _entryTitle.value = ""
        _entryText.value = ""
        _entryMood.value = null
        _entryLocationName.value = ""
        _entryImageUris.value = emptyList()
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }
}
