package com.example.fooddiary.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddiary.data.MealRepository
import com.example.fooddiary.data.local.entity.MealEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TimelineSection(
    val date: String,
    val meals: List<MealEntity>
)

data class TimelineUiState(
    val sections: List<TimelineSection> = emptyList(),
    val today: String = LocalDate.now().toString(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllMeals().collect { meals ->
                val sections = meals.groupBy { it.date }
                    .map { (date, dateMeals) -> TimelineSection(date = date, meals = dateMeals) }
                _uiState.update {
                    it.copy(sections = sections, isLoading = false)
                }
            }
        }
    }
}