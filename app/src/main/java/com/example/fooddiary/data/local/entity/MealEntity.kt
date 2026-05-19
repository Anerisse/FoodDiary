package com.example.fooddiary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,        // "2026-05-19"
    val time: String,        // "14:30"
    val mealName: String,
    val productName: String? = null,
    val brand: String? = null,
    val calories: String? = null,
    val imageUrl: String? = null,
    val barcode: String? = null
)