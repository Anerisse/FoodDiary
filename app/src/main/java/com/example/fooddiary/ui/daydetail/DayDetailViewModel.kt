package com.example.fooddiary.ui.daydetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddiary.data.MealRepository
import com.example.fooddiary.data.local.entity.MealEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DayDetailUiState(
    val date: String = "",
    val meals: List<MealEntity> = emptyList(),
    val selectedMealIds: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false
)

@HiltViewModel
class DayDetailViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DayDetailUiState())
    val uiState: StateFlow<DayDetailUiState> = _uiState.asStateFlow()

    fun loadMealsForDate(date: String) {
        _uiState.update { it.copy(date = date) }
        viewModelScope.launch {
            repository.getMealsByDate(date).collect { meals ->
                _uiState.update { it.copy(meals = meals) }
            }
        }
    }

    fun onMealLongPress(mealId: Long) {
        val current = _uiState.value
        if (!current.isSelectionMode) {
            _uiState.update {
                it.copy(
                    isSelectionMode = true,
                    selectedMealIds = setOf(mealId)
                )
            }
        }
    }

    fun onMealTap(mealId: Long) {
        val current = _uiState.value
        if (current.isSelectionMode) {
            val newSelected = if (current.selectedMealIds.contains(mealId)) {
                current.selectedMealIds - mealId
            } else {
                current.selectedMealIds + mealId
            }
            _uiState.update {
                it.copy(
                    selectedMealIds = newSelected,
                    isSelectionMode = newSelected.isNotEmpty()
                )
            }
        }
    }

    fun deleteSelectedMeals() {
        val mealsToDelete = _uiState.value.meals.filter {
            it.id in _uiState.value.selectedMealIds
        }
        viewModelScope.launch {
            mealsToDelete.forEach { repository.deleteMeal(it) }
            _uiState.update {
                it.copy(selectedMealIds = emptySet(), isSelectionMode = false)
            }
        }
    }

    fun exitSelectionMode() {
        _uiState.update { it.copy(selectedMealIds = emptySet(), isSelectionMode = false) }
    }
}