package com.example.mezzalogix.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mezzalogix.dao.RecipeIngredientDAO
import com.example.mezzalogix.entity.RecipeIngredientEntity

@Database(entities = [RecipeIngredientEntity::class], version = 1)
abstract class RecipeIngredientDatabase : RoomDatabase() {
    abstract fun recipeIngredientDao(): RecipeIngredientDAO
}