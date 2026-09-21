package com.example.fooddiary.ui.addmeal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    viewModel: AddMealViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onSearchClick: (String) -> Unit = {},
    initialDate: String? = null,
    selectedProductName: String? = null,
    selectedProductBrand: String? = null,
    selectedProductCalories: String? = null,
    selectedProductImage: String? = null
) {
    val uiState by viewModel.uiState.collectAsState()


    LaunchedEffect(initialDate) {
        initialDate?.let { viewModel.setDate(it) }
    }


    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    LaunchedEffect(selectedProductName) {
        if (selectedProductName != null) {
            viewModel.onProductSelected(
                name = selectedProductName,
                brand = selectedProductBrand,
                calories = selectedProductCalories,
                imageUrl = selectedProductImage,
                barcode = null
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Добавить блюдо") },
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Поле даты
            OutlinedTextField(
                value = uiState.date,
                onValueChange = { viewModel.onDateChanged(it) },
                label = { Text("Дата") },
                modifier = Modifier.fillMaxWidth()
            )

            // Поле времени
            OutlinedTextField(
                value = uiState.time,
                onValueChange = { viewModel.onTimeChanged(it) },
                label = { Text("Время") },
                modifier = Modifier.fillMaxWidth()
            )

            // Название блюда с кнопкой поиска
            OutlinedTextField(
                value = uiState.mealName,
                onValueChange = { viewModel.onMealNameChanged(it) },
                label = { Text("Название блюда") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { onSearchClick(uiState.mealName) }) {
                        Text("🔍", fontSize = 20.sp)
                    }
                }
            )

            if (uiState.productName != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Выбранный продукт:", style = MaterialTheme.typography.labelMedium)
                        Text(uiState.productName ?: "", style = MaterialTheme.typography.titleMedium)
                        if (uiState.brand != null) {
                            Text("Бренд: ${uiState.brand}")
                        }
                        if (uiState.calories != null) {
                            Text("Калории: ${uiState.calories}")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Кнопка сохранить
            Button(
                onClick = { viewModel.saveMeal() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.mealName.isNotBlank()
            ) {
                Text("Сохранить")
            }
        }
    }
}