package com.example.fooddiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.fooddiary.ui.addmeal.AddMealScreen
import com.example.fooddiary.ui.calendar.CalendarScreen
import com.example.fooddiary.ui.daydetail.DayDetailScreen
import com.example.fooddiary.ui.search.SearchScreen
import com.example.fooddiary.ui.theme.FoodDiaryTheme
import com.example.fooddiary.ui.timeline.TimelineScreen
import dagger.hilt.android.AndroidEntryPoint

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private const val MAIN_GRAPH_ROUTE = "main_graph"

private val topLevelDestinations = listOf(
    TopLevelDestination("calendar", "Календарь", Icons.Filled.DateRange),
    TopLevelDestination("timeline", "Хронология", Icons.AutoMirrored.Filled.List)
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodDiaryTheme {
                val navController = rememberNavController()
                FoodDiaryNavHost(navController)
            }
        }
    }
}

@Composable
private fun FoodDiaryNavHost(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = currentDestination?.hierarchy
        ?.any { destination -> topLevelDestinations.any { it.route == destination.route } } == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        val selected = currentDestination.hierarchy
                            .any { it.route == destination.route }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MAIN_GRAPH_ROUTE,
            modifier = Modifier.padding(innerPadding)
        ) {
            navigation(startDestination = "calendar", route = MAIN_GRAPH_ROUTE) {
                composable("calendar") {
                    CalendarScreen(
                        onAddMealClick = { navController.navigate("add_meal") },
                        onDateClick = { date ->
                            navController.navigate("day_detail/${date.toString()}")
                        }
                    )
                }
                composable("timeline") {
                    TimelineScreen()
                }
            }

            composable("add_meal?date={date}") { backStackEntry ->
                val date = backStackEntry.arguments?.getString("date")

                val productName = backStackEntry.savedStateHandle.get<String>("product_name")
                val productBrand = backStackEntry.savedStateHandle.get<String>("product_brand")
                val productCalories = backStackEntry.savedStateHandle.get<String>("product_calories")
                val productImage = backStackEntry.savedStateHandle.get<String>("product_image")

                AddMealScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onSearchClick = { query ->
                        navController.navigate("search") {
                            launchSingleTop = true
                        }
                        // Передаём запрос через savedStateHandle
                        navController.getBackStackEntry("search")
                            .savedStateHandle
                            .set("search_query", query)
                    },
                    initialDate = date,
                    selectedProductName = productName,
                    selectedProductBrand = productBrand,
                    selectedProductCalories = productCalories,
                    selectedProductImage = productImage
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

            composable("search") { backStackEntry ->
                val query = backStackEntry.savedStateHandle.get<String>("search_query") ?: ""
                SearchScreen(
                    initialQuery = query,
                    onProductSelected = { product ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("product_name", product.productName)
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("product_brand", product.brands)
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("product_calories", product.nutriments?.energyKcal?.toString())
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("product_image", product.imageUrl)
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}