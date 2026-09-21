package com.example.fooddiary.data

import com.example.fooddiary.data.local.dao.MealDao
import com.example.fooddiary.data.local.entity.MealEntity
import com.example.fooddiary.data.remote.OpenFoodFactsService
import com.example.fooddiary.data.remote.Product
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(
    private val mealDao: MealDao,
    private val apiService: OpenFoodFactsService
) {
    fun getMealsByDate(date: String): Flow<List<MealEntity>> {
        return mealDao.getMealsByDate(date)
    }

    fun getAllDatesWithMeals(): Flow<List<String>> {
        return mealDao.getAllDatesWithMeals()
    }

    fun getAllMeals(): Flow<List<MealEntity>> {
        return mealDao.getAllMeals()
    }

    suspend fun insertMeal(meal: MealEntity) {
        mealDao.insertMeal(meal)
    }

    suspend fun deleteMeal(meal: MealEntity) {
        mealDao.deleteMeal(meal)
    }

    suspend fun searchProducts(query: String): List<Product> {
        return try {
            val response = apiService.searchProducts(query)
            response.products
        } catch (e: Exception) {
            emptyList()
        }
    }
}