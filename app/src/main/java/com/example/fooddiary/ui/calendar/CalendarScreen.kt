package com.example.fooddiary.ui.calendar

import android.R.attr.fontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    onAddMealClick: () -> Unit = {},
    onDateClick: (LocalDate) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(
                    "FoodDiary",
                    modifier = Modifier.padding(start = 12.dp),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp
                )},
                modifier = Modifier.statusBarsPadding()
            )
        } ,
        // FAB добалвения блюда
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMealClick
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Заголовок месяца и стрелки
            MonthHeader(
                month = uiState.currentMonth,
                onPreviousMonth = {
                    viewModel.onMonthChanged(uiState.currentMonth.minusMonths(1))
                },
                onNextMonth = {
                    viewModel.onMonthChanged(uiState.currentMonth.plusMonths(1))
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Дни недели
            DaysOfWeekHeader()

            // Сетка дней
            CalendarGrid(
                month = uiState.currentMonth,
                selectedDate = uiState.selectedDate,
                datesWithMeals = uiState.datesWithMeals,
                onDateClick = { date ->
                    viewModel.onDateSelected(date)
                    onDateClick(date)
                }
            )
        }
    }
}

@Composable
fun MonthHeader(
    month: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val monthNames = listOf(
        "Январь", "Февраль", "Март", "Апрель",
        "Май", "Июнь", "Июль", "Август",
        "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val monthName = monthNames[month.monthValue - 1]

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPreviousMonth) {
            Text("←",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold)
        }
        Text(
            text = "$monthName ${month.year}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onNextMonth) {
            Text("→",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DaysOfWeekHeader() {
    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    Row(modifier = Modifier.fillMaxWidth()) {
        days.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun CalendarGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    datesWithMeals: Set<LocalDate>,
    onDateClick: (LocalDate) -> Unit
) {
    val daysInMonth = month.lengthOfMonth()
    val firstDayOfMonth = month.atDay(1)
    val firstDayOfWeek = (firstDayOfMonth.dayOfWeek.value - 1) // Пн=0, Вс=6

    val totalCells = firstDayOfWeek + daysInMonth
    val rows = (totalCells + 6) / 7
    val cells = rows * 7

    val days = mutableListOf<LocalDate?>()
    // Пустые ячейки перед первым днём
    repeat(firstDayOfWeek) { days.add(null) }
    // Дни месяца
    for (day in 1..daysInMonth) {
        days.add(month.atDay(day))
    }
    // Пустые ячейки после последнего дня
    repeat(cells - days.size) { days.add(null) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(days) { date ->
            DayCell(
                date = date,
                isSelected = date == selectedDate,
                hasMeal = date != null && datesWithMeals.contains(date),
                onClick = { date?.let { onDateClick(it) } }
            )
        }
    }
}

@Composable
fun DayCell(
    date: LocalDate?,
    isSelected: Boolean,
    hasMeal: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    else -> Color.Transparent
                },
                shape = MaterialTheme.shapes.small
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date?.dayOfMonth?.toString() ?: "",
                fontSize = 14.sp
            )
            if (hasMeal) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            Color(0xFF64B5F6), // Голубая точка
                            shape = MaterialTheme.shapes.small
                        )
                )
            }
        }
    }
}
