package com.example.fooddiary.data.local.dao

import androidx.room.*
import com.example.fooddiary.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity)

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    @Query("SELECT * FROM meals WHERE date = :date ORDER BY time ASC")
    fun getMealsByDate(date: String): Flow<List<MealEntity>>

    @Query("SELECT DISTINCT date FROM meals ORDER BY date DESC")
    fun getAllDatesWithMeals(): Flow<List<String>>

    @Query("SELECT * FROM meals ORDER BY date ASC, time ASC")
    fun getAllMeals(): Flow<List<MealEntity>>
}