package com.example.fooddiary.ui.daydetail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DayDetailScreen(
    date: String,
    viewModel: DayDetailViewModel = hiltViewModel(),
    onAddMealClick: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(date) {
        viewModel.loadMealsForDate(date)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Блюда за $date") },
                navigationIcon = {
                    if (uiState.isSelectionMode) {
                        TextButton(onClick = { viewModel.exitSelectionMode() }) {
                            Text("Отмена")
                        }
                    }
                },
                actions = {
                    if (uiState.isSelectionMode) {
                        IconButton(onClick = { viewModel.deleteSelectedMeals() }) {
                            Text("🗑", fontSize = 20.sp)
                        }
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMealClick
            ) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { padding ->
        if (uiState.meals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Нет блюд за этот день", fontSize = 16.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.meals, key = { it.id }) { meal ->
                    val isSelected = meal.id in uiState.selectedMealIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (uiState.isSelectionMode) {
                                        viewModel.onMealTap(meal.id)
                                    }
                                },
                                onLongClick = {
                                    viewModel.onMealLongPress(meal.id)
                                }
                            ),

                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp  // лёгкая тень
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = meal.mealName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${meal.time}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                            if (meal.brand != null) {
                                Text(text = meal.brand, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (meal.calories != null) {
                                Text(text = "${meal.calories} ккал", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}