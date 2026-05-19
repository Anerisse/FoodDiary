package com.example.fooddiary

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fooddiary.ui.addmeal.AddMealScreen
import com.example.fooddiary.ui.calendar.CalendarScreen
import com.example.fooddiary.ui.daydetail.DayDetailScreen

import com.example.fooddiary.ui.theme.FoodDiaryTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodDiaryTheme {
                val navController = rememberNavController()

                // НАВИГАЦИЯ
                NavHost(
                    navController = navController,
                    startDestination = "calendar"
                ) {
                    composable("calendar") {
                        CalendarScreen(
                            onAddMealClick = {
                                navController.navigate("add_meal")
                            },
                            onDateClick = { date ->
                                navController.navigate("day_detail/${date.toString()}")
                            }
                        )
                    }

                    composable("add_meal?date={date}") { backStackEntry ->
                        val date = backStackEntry.arguments?.getString("date")
                        AddMealScreen(
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onSearchClick = {
                                // Пока заглушка, позже сделаем поиск
                            },
                            initialDate = date
                        )
                    }

                    composable("day_detail/{date}") { backStackEntry ->
                        val date = backStackEntry.arguments?.getString("date") ?: ""
                        DayDetailScreen(
                            date = date,
                            onAddMealClick = {
                                navController.navigate("add_meal?date=$date")
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FoodDiaryTheme {
        Greeting("Android")
    }
}