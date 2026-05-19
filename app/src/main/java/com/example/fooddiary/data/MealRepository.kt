package com.example.fooddiary.data

import com.example.fooddiary.data.local.dao.MealDao
import com.example.fooddiary.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(
    private val mealDao: MealDao
) {
    fun getMealsByDate(date: String): Flow<List<MealEntity>> {
        return mealDao.getMealsByDate(date)
    }

    fun getAllDatesWithMeals(): Flow<List<String>> {
        return mealDao.getAllDatesWithMeals()
    }

    suspend fun insertMeal(meal: MealEntity) {
        mealDao.insertMeal(meal)
    }

    suspend fun deleteMeal(meal: MealEntity) {
        mealDao.deleteMeal(meal)
    }
}