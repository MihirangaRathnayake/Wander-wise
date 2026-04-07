package lk.nibm.kd.hdse251f.wanderwise.ui.screens.itinerary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.ItineraryDay
import lk.nibm.kd.hdse251f.wanderwise.data.local.ItineraryItem
import lk.nibm.kd.hdse251f.wanderwise.data.local.Place
import lk.nibm.kd.hdse251f.wanderwise.data.repository.ItineraryRepository
import lk.nibm.kd.hdse251f.wanderwise.data.repository.PlaceRepository
import lk.nibm.kd.hdse251f.wanderwise.data.repository.TripRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ItineraryViewModel @Inject constructor(
    private val itineraryRepository: ItineraryRepository,
    private val tripRepository: TripRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _tripId = MutableStateFlow(0L)

    val days: StateFlow<List<ItineraryDay>> = _tripId.flatMapLatest { id ->
        if (id > 0) itineraryRepository.getDaysByTrip(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDayId = MutableStateFlow(0L)
    val selectedDayId: StateFlow<Long> = _selectedDayId.asStateFlow()

    val currentDayItems: StateFlow<List<ItineraryItem>> = _selectedDayId.flatMapLatest { dayId ->
        if (dayId > 0) itineraryRepository.getItemsByDay(dayId) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _totalCost = MutableStateFlow(0.0)
    val totalCost: StateFlow<Double> = _totalCost.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    // Available places for selection
    val availablePlaces: StateFlow<List<Place>> = placeRepository.getAllPlaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Item form fields
    private val _itemTitle = MutableStateFlow("")
    val itemTitle: StateFlow<String> = _itemTitle.asStateFlow()
    private val _itemType = MutableStateFlow("ATTRACTION")
    val itemType: StateFlow<String> = _itemType.asStateFlow()
    private val _itemStartTime = MutableStateFlow("")
    val itemStartTime: StateFlow<String> = _itemStartTime.asStateFlow()
    private val _itemEndTime = MutableStateFlow("")
    val itemEndTime: StateFlow<String> = _itemEndTime.asStateFlow()
    private val _itemCost = MutableStateFlow("")
    val itemCost: StateFlow<String> = _itemCost.asStateFlow()
    private val _itemNotes = MutableStateFlow("")
    val itemNotes: StateFlow<String> = _itemNotes.asStateFlow()

    // Selected place for item
    private val _selectedPlaceId = MutableStateFlow<Long?>(null)
    val selectedPlaceId: StateFlow<Long?> = _selectedPlaceId.asStateFlow()

    // Place to show on map (for viewing location)
    private val _placeToShow = MutableStateFlow<Place?>(null)
    val placeToShow: StateFlow<Place?> = _placeToShow.asStateFlow()

    fun updateItemTitle(v: String) { _itemTitle.value = v }
    fun updateItemType(v: String) { _itemType.value = v }
    fun updateItemStartTime(v: String) { _itemStartTime.value = v }
    fun updateItemEndTime(v: String) { _itemEndTime.value = v }
    fun updateItemCost(v: String) { _itemCost.value = v }
    fun updateItemNotes(v: String) { _itemNotes.value = v }
    fun updateSelectedPlaceId(id: Long?) { _selectedPlaceId.value = id }

    fun setTripId(tripId: Long) {
        _tripId.value = tripId
        viewModelScope.launch {
            generateDaysIfNeeded(tripId)
            refreshTotalCost(tripId)
        }
    }

    fun selectDay(dayId: Long) {
        _selectedDayId.value = dayId
    }

    private suspend fun generateDaysIfNeeded(tripId: Long) {
        val existingDays = itineraryRepository.getDaysByTrip(tripId).first()
        if (existingDays.isNotEmpty()) {
            _selectedDayId.value = existingDays.first().id
            return
        }
        val trip = tripRepository.getTripById(tripId) ?: return
        try {
            val start = LocalDate.parse(trip.startDate, DateTimeFormatter.ISO_LOCAL_DATE)
            val end = LocalDate.parse(trip.endDate, DateTimeFormatter.ISO_LOCAL_DATE)
            val numDays = (ChronoUnit.DAYS.between(start, end) + 1).toInt().coerceIn(1, 30)
            for (i in 1..numDays) {
                val date = start.plusDays((i - 1).toLong())
                itineraryRepository.insertDay(
                    ItineraryDay(tripId = tripId, dayNumber = i, date = date.toString())
                )
            }
            val freshDays = itineraryRepository.getDaysByTrip(tripId).first()
            if (freshDays.isNotEmpty()) _selectedDayId.value = freshDays.first().id
        } catch (_: Exception) {
            // If dates can't be parsed, create 1 default day
            val id = itineraryRepository.insertDay(ItineraryDay(tripId = tripId, dayNumber = 1, date = trip.startDate))
            _selectedDayId.value = id
        }
    }

    fun addItem() {
        val dayId = _selectedDayId.value
        if (dayId <= 0 || _itemTitle.value.isBlank()) return
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val item = ItineraryItem(
                    dayId = dayId,
                    placeId = _selectedPlaceId.value,
                    title = _itemTitle.value.trim(),
                    type = _itemType.value,
                    startTime = _itemStartTime.value.trim().ifBlank { null },
                    endTime = _itemEndTime.value.trim().ifBlank { null },
                    estimatedCost = _itemCost.value.toDoubleOrNull(),
                    notes = _itemNotes.value.trim()
                )
                val id = itineraryRepository.insertItem(item)
                clearItemForm()
                refreshTotalCost(_tripId.value)
                _saveState.value = UiState.Success(id)
            } catch (e: Exception) {
                _saveState.value = UiState.Error(e.message ?: "Failed to add item")
            }
        }
    }

    fun deleteItem(item: ItineraryItem) {
        viewModelScope.launch {
            itineraryRepository.deleteItem(item)
            refreshTotalCost(_tripId.value)
        }
    }

    private suspend fun refreshTotalCost(tripId: Long) {
        _totalCost.value = itineraryRepository.getTripCostTotal(tripId)
    }

    fun clearItemForm() {
        _itemTitle.value = ""
        _itemType.value = "ATTRACTION"
        _itemStartTime.value = ""
        _itemEndTime.value = ""
        _itemCost.value = ""
        _itemNotes.value = ""
        _selectedPlaceId.value = null
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }

    // Show location for an itinerary item
    fun showLocationForItem(item: ItineraryItem) {
        val placeId = item.placeId ?: return
        viewModelScope.launch {
            val place = placeRepository.getPlaceById(placeId)
            _placeToShow.value = place
        }
    }

    fun clearPlaceToShow() {
        _placeToShow.value = null
    }

    // Get place name for display
    suspend fun getPlaceNameById(placeId: Long): String? {
        return placeRepository.getPlaceById(placeId)?.name
    }

    companion object {
        val ITEM_TYPES = listOf("MUST_SEE", "OPTIONAL", "RESTAURANT", "TRANSPORT", "ATTRACTION")
    }
}

