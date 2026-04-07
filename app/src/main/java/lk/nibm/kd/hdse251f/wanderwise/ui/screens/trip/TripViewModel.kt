package lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.Trip
import lk.nibm.kd.hdse251f.wanderwise.data.repository.TripRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils
import javax.inject.Inject

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripRepository: TripRepository
) : ViewModel() {

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    private val _tripDetail = MutableStateFlow<UiState<Trip>>(UiState.Idle)
    val tripDetail: StateFlow<UiState<Trip>> = _tripDetail.asStateFlow()

    // Form fields
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _startDate = MutableStateFlow("")
    val startDate: StateFlow<String> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow("")
    val endDate: StateFlow<String> = _endDate.asStateFlow()

    private val _baseLat = MutableStateFlow(LocationUtils.KANDY_LAT.toString())
    val baseLat: StateFlow<String> = _baseLat.asStateFlow()

    private val _baseLng = MutableStateFlow(LocationUtils.KANDY_LNG.toString())
    val baseLng: StateFlow<String> = _baseLng.asStateFlow()

    private val _budget = MutableStateFlow("")
    val budget: StateFlow<String> = _budget.asStateFlow()

    private val _currency = MutableStateFlow("LKR")
    val currency: StateFlow<String> = _currency.asStateFlow()

    fun updateTitle(value: String) { _title.value = value }
    fun updateDescription(value: String) { _description.value = value }
    fun updateStartDate(value: String) { _startDate.value = value }
    fun updateEndDate(value: String) { _endDate.value = value }
    fun updateBaseLat(value: String) { _baseLat.value = value }
    fun updateBaseLng(value: String) { _baseLng.value = value }
    fun updateBudget(value: String) { _budget.value = value }
    fun updateCurrency(value: String) { _currency.value = value }

    fun loadTrip(tripId: Long) {
        viewModelScope.launch {
            _tripDetail.value = UiState.Loading
            val trip = tripRepository.getTripById(tripId)
            if (trip != null) {
                _title.value = trip.title
                _description.value = trip.description
                _startDate.value = trip.startDate
                _endDate.value = trip.endDate
                _baseLat.value = trip.baseLat.toString()
                _baseLng.value = trip.baseLng.toString()
                _budget.value = trip.totalBudget?.toString() ?: ""
                _currency.value = trip.currency
                _tripDetail.value = UiState.Success(trip)
            } else {
                _tripDetail.value = UiState.Error("Trip not found")
            }
        }
    }

    fun saveTrip(existingId: Long? = null) {
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val trip = Trip(
                    id = existingId ?: 0,
                    title = _title.value.trim(),
                    description = _description.value.trim(),
                    startDate = _startDate.value.trim(),
                    endDate = _endDate.value.trim(),
                    baseLat = _baseLat.value.toDoubleOrNull() ?: LocationUtils.KANDY_LAT,
                    baseLng = _baseLng.value.toDoubleOrNull() ?: LocationUtils.KANDY_LNG,
                    totalBudget = _budget.value.toDoubleOrNull(),
                    currency = _currency.value.ifBlank { "LKR" }
                )
                if (existingId != null) {
                    tripRepository.updateTrip(trip)
                    _saveState.value = UiState.Success(existingId)
                } else {
                    val id = tripRepository.insertTrip(trip)
                    _saveState.value = UiState.Success(id)
                }
            } catch (e: Exception) {
                _saveState.value = UiState.Error(e.message ?: "Failed to save trip")
            }
        }
    }

    fun deleteTrip(tripId: Long) {
        viewModelScope.launch { tripRepository.deleteTripById(tripId) }
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }

    fun clearForm() {
        _title.value = ""
        _description.value = ""
        _startDate.value = ""
        _endDate.value = ""
        _baseLat.value = LocationUtils.KANDY_LAT.toString()
        _baseLng.value = LocationUtils.KANDY_LNG.toString()
        _budget.value = ""
        _currency.value = "LKR"
        _saveState.value = UiState.Idle
        _tripDetail.value = UiState.Idle
    }
}
