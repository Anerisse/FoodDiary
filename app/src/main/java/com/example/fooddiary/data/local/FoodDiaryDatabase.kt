package com.example.fooddiary.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fooddiary.data.local.dao.MealDao
import com.example.fooddiary.data.local.entity.MealEntity

@Database(
    entities = [MealEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FoodDiaryDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
}