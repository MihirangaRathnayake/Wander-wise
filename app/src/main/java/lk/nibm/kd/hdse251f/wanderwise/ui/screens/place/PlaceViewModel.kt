package lk.nibm.kd.hdse251f.wanderwise.ui.screens.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.Place
import lk.nibm.kd.hdse251f.wanderwise.data.repository.PlaceRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlaceViewModel @Inject constructor(
    private val placeRepository: PlaceRepository
) : ViewModel() {

    init {
        viewModelScope.launch { placeRepository.seedIfEmpty() }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val places: StateFlow<List<Place>> = combine(_searchQuery, _selectedCategory) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        when {
            query.isNotBlank() -> placeRepository.searchPlaces(query)
            category != null -> placeRepository.getPlacesByCategory(category)
            else -> placeRepository.getAllPlaces()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _placeDetail = MutableStateFlow<UiState<Place>>(UiState.Idle)
    val placeDetail: StateFlow<UiState<Place>> = _placeDetail.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    // Form fields
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()
    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()
    private val _lat = MutableStateFlow("")
    val lat: StateFlow<String> = _lat.asStateFlow()
    private val _lng = MutableStateFlow("")
    val lng: StateFlow<String> = _lng.asStateFlow()
    private val _category = MutableStateFlow("Attraction")
    val category: StateFlow<String> = _category.asStateFlow()
    private val _address = MutableStateFlow("")
    val address: StateFlow<String> = _address.asStateFlow()
    private val _openingTime = MutableStateFlow("")
    val openingTime: StateFlow<String> = _openingTime.asStateFlow()
    private val _closingTime = MutableStateFlow("")
    val closingTime: StateFlow<String> = _closingTime.asStateFlow()
    private val _safetyInfo = MutableStateFlow("")
    val safetyInfo: StateFlow<String> = _safetyInfo.asStateFlow()
    private val _localPhrases = MutableStateFlow("")
    val localPhrases: StateFlow<String> = _localPhrases.asStateFlow()
    private val _dressCode = MutableStateFlow("")
    val dressCode: StateFlow<String> = _dressCode.asStateFlow()
    private val _transportInfo = MutableStateFlow("")
    val transportInfo: StateFlow<String> = _transportInfo.asStateFlow()

    fun updateSearchQuery(q: String) { _searchQuery.value = q }
    fun updateSelectedCategory(c: String?) { _selectedCategory.value = c }
    fun updateName(v: String) { _name.value = v }
    fun updateDescription(v: String) { _description.value = v }
    fun updateLat(v: String) { _lat.value = v }
    fun updateLng(v: String) { _lng.value = v }
    fun updateCategory(v: String) { _category.value = v }
    fun updateAddress(v: String) { _address.value = v }
    fun updateOpeningTime(v: String) { _openingTime.value = v }
    fun updateClosingTime(v: String) { _closingTime.value = v }
    fun updateSafetyInfo(v: String) { _safetyInfo.value = v }
    fun updateLocalPhrases(v: String) { _localPhrases.value = v }
    fun updateDressCode(v: String) { _dressCode.value = v }
    fun updateTransportInfo(v: String) { _transportInfo.value = v }

    fun loadPlace(placeId: Long) {
        viewModelScope.launch {
            _placeDetail.value = UiState.Loading
            val place = placeRepository.getPlaceById(placeId)
            if (place != null) {
                _name.value = place.name
                _description.value = place.description
                _lat.value = place.lat.toString()
                _lng.value = place.lng.toString()
                _category.value = place.category
                _address.value = place.address
                _openingTime.value = place.openingTime ?: ""
                _closingTime.value = place.closingTime ?: ""
                _safetyInfo.value = place.safetyInfo ?: ""
                _localPhrases.value = place.localPhrases ?: ""
                _dressCode.value = place.dressCode ?: ""
                _transportInfo.value = place.transportInfo ?: ""
                _placeDetail.value = UiState.Success(place)
            } else {
                _placeDetail.value = UiState.Error("Place not found")
            }
        }
    }

    fun savePlace(existingId: Long? = null) {
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val place = Place(
                    id = existingId ?: 0,
                    name = _name.value.trim(),
                    description = _description.value.trim(),
                    lat = _lat.value.toDoubleOrNull() ?: 0.0,
                    lng = _lng.value.toDoubleOrNull() ?: 0.0,
                    category = _category.value,
                    address = _address.value.trim(),
                    openingTime = _openingTime.value.trim().ifBlank { null },
                    closingTime = _closingTime.value.trim().ifBlank { null },
                    safetyInfo = _safetyInfo.value.trim().ifBlank { null },
                    localPhrases = _localPhrases.value.trim().ifBlank { null },
                    dressCode = _dressCode.value.trim().ifBlank { null },
                    transportInfo = _transportInfo.value.trim().ifBlank { null }
                )
                if (existingId != null) {
                    placeRepository.updatePlace(place)
                    _saveState.value = UiState.Success(existingId)
                } else {
                    val id = placeRepository.insertPlace(place)
                    _saveState.value = UiState.Success(id)
                }
            } catch (e: Exception) {
                _saveState.value = UiState.Error(e.message ?: "Failed to save place")
            }
        }
    }

    fun deletePlace(place: Place) {
        viewModelScope.launch { placeRepository.deletePlace(place) }
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }

    fun clearForm() {
        _name.value = ""
        _description.value = ""
        _lat.value = ""
        _lng.value = ""
        _category.value = "Attraction"
        _address.value = ""
        _openingTime.value = ""
        _closingTime.value = ""
        _safetyInfo.value = ""
        _localPhrases.value = ""
        _dressCode.value = ""
        _transportInfo.value = ""
        _saveState.value = UiState.Idle
        _placeDetail.value = UiState.Idle
    }

    companion object {
        val CATEGORIES = listOf("Attraction", "Restaurant", "Hotel", "Transport", "Shopping", "Nature", "Temple", "Beach", "Museum")
    }
}

