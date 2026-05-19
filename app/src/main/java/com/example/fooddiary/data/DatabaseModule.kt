package com.example.fooddiary.data

import androidx.room.Room
import com.example.fooddiary.data.local.FoodDiaryDatabase
import com.example.fooddiary.data.local.dao.MealDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(app: android.app.Application): FoodDiaryDatabase {
        return Room.databaseBuilder(
            app,
            FoodDiaryDatabase::class.java,
            "food_diary.db"
        ).build()
    }

    @Provides
    fun provideMealDao(db: FoodDiaryDatabase): MealDao {
        return db.mealDao()
    }
}