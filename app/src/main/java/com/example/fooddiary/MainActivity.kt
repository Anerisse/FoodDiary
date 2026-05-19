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
                                // Пока заглушка, позже сделаем экран деталей
                            }
                        )
                    }

                    composable("add_meal") {
                        AddMealScreen(
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onSearchClick = {
                                // Пока заглушка, позже сделаем поиск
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