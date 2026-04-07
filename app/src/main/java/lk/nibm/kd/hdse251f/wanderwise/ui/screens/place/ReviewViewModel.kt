package lk.nibm.kd.hdse251f.wanderwise.ui.screens.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.Review
import lk.nibm.kd.hdse251f.wanderwise.data.repository.AuthRepository
import lk.nibm.kd.hdse251f.wanderwise.data.repository.ReviewRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val reviewRepository: ReviewRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _placeId = MutableStateFlow(0L)

    val reviews: StateFlow<List<Review>> = _placeId.flatMapLatest { id ->
        if (id > 0) reviewRepository.getReviewsByPlace(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _rating = MutableStateFlow(5f)
    val rating: StateFlow<Float> = _rating.asStateFlow()

    private val _comment = MutableStateFlow("")
    val comment: StateFlow<String> = _comment.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    fun setPlaceId(id: Long) { _placeId.value = id }
    fun updateRating(r: Float) { _rating.value = r }
    fun updateComment(c: String) { _comment.value = c }

    fun submitReview() {
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val review = Review(
                    placeId = _placeId.value,
                    userEmail = authRepository.currentUser?.email ?: "Anonymous",
                    rating = _rating.value,
                    comment = _comment.value.trim(),
                    dateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                )
                val id = reviewRepository.insertReview(review)
                _comment.value = ""
                _rating.value = 5f
                _saveState.value = UiState.Success(id)
            } catch (e: Exception) {
                _saveState.value = UiState.Error(e.message ?: "Failed to submit review")
            }
        }
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }
}

