package com.example.fooddiary.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddiary.data.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val datesWithMeals: Set<LocalDate> = emptySet()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadDatesWithMeals()
    }

    private fun loadDatesWithMeals() {
        viewModelScope.launch {
            repository.getAllDatesWithMeals().collect { dateStrings ->
                val dates = dateStrings.map { LocalDate.parse(it) }.toSet()
                _uiState.update { it.copy(datesWithMeals = dates) }
            }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onMonthChanged(month: YearMonth) {
        _uiState.update { it.copy(currentMonth = month) }
    }
}