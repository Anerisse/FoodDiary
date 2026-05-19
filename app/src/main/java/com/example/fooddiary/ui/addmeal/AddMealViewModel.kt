package com.example.fooddiary.ui.addmeal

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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class AddMealUiState(
    val date: String = LocalDate.now().toString(),
    val time: String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
    val mealName: String = "",
    val productName: String? = null,
    val brand: String? = null,
    val calories: String? = null,
    val imageUrl: String? = null,
    val barcode: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class AddMealViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMealUiState())
    val uiState: StateFlow<AddMealUiState> = _uiState.asStateFlow()

    fun onMealNameChanged(name: String) {
        _uiState.update { it.copy(mealName = name) }
    }

    fun onDateChanged(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    fun onTimeChanged(time: String) {
        _uiState.update { it.copy(time = time) }
    }

    fun onProductSelected(name: String?, brand: String?, calories: String?, imageUrl: String?, barcode: String?) {
        _uiState.update {
            it.copy(
                mealName = name ?: it.mealName,
                productName = name,
                brand = brand,
                calories = calories,
                imageUrl = imageUrl,
                barcode = barcode
            )
        }
    }

    fun saveMeal() {
        val state = _uiState.value
        if (state.mealName.isBlank()) return

        viewModelScope.launch {
            repository.insertMeal(
                MealEntity(
                    date = state.date,
                    time = state.time,
                    mealName = state.mealName,
                    productName = state.productName,
                    brand = state.brand,
                    calories = state.calories,
                    imageUrl = state.imageUrl,
                    barcode = state.barcode
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
    fun setDate(date: String) {
        _uiState.update { it.copy(date = date) }
    }
}