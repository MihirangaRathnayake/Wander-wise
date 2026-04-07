package lk.nibm.kd.hdse251f.wanderwise.ui.screens.dashboard

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.Trip
import lk.nibm.kd.hdse251f.wanderwise.data.repository.TripRepository
import lk.nibm.kd.hdse251f.wanderwise.data.repository.WeatherRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import lk.nibm.kd.hdse251f.wanderwise.domain.model.Weather
import lk.nibm.kd.hdse251f.wanderwise.util.Constants
import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val tripRepository: TripRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _weatherState = MutableStateFlow<UiState<Weather>>(UiState.Loading)
    val weatherState: StateFlow<UiState<Weather>> = _weatherState.asStateFlow()

    val trips: StateFlow<List<Trip>> = tripRepository.getAllTrips()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentLat = MutableStateFlow(LocationUtils.KANDY_LAT)
    val currentLat: StateFlow<Double> = _currentLat.asStateFlow()

    private val _currentLng = MutableStateFlow(LocationUtils.KANDY_LNG)
    val currentLng: StateFlow<Double> = _currentLng.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /** Track whether we've already received a real GPS fix */
    private var locationReceived = false

    /** Keep a reference so we can stop updates later */
    private var locationCallback: LocationCallback? = null

    init {
        fetchWeather()
    }

    fun fetchWeather() {
        viewModelScope.launch {
            _weatherState.value = UiState.Loading
            val result = weatherRepository.getWeather(
                _currentLat.value, _currentLng.value, Constants.WEATHER_API_KEY
            )
            _weatherState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Failed to load weather") }
            )
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = weatherRepository.getWeather(
                _currentLat.value, _currentLng.value, Constants.WEATHER_API_KEY
            )
            _weatherState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Failed to load weather") }
            )
            _isRefreshing.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun updateLocation(hasPermission: Boolean) {
        if (!hasPermission) {
            _currentLat.value = LocationUtils.KANDY_LAT
            _currentLng.value = LocationUtils.KANDY_LNG
            fetchWeather()
            return
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        // 1) Try lastLocation first (fast, may be null)
        fusedClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                _currentLat.value = location.latitude
                _currentLng.value = location.longitude
                locationReceived = true
                fetchWeather()
            }
        }

        // 2) Always request a fresh location update — this is the reliable path
        //    because lastLocation is often null if no app recently fetched GPS.
        stopLocationUpdates() // remove any previous callback
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000L)
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(5_000L)
            .setMaxUpdates(3) // get a few fixes then stop automatically
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                _currentLat.value = loc.latitude
                _currentLng.value = loc.longitude
                if (!locationReceived) {
                    locationReceived = true
                    fetchWeather()
                }
            }
        }
        locationCallback = callback
        fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    private fun stopLocationUpdates() {
        locationCallback?.let {
            LocationServices.getFusedLocationProviderClient(context).removeLocationUpdates(it)
            locationCallback = null
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepository.deleteTrip(trip)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }
}
