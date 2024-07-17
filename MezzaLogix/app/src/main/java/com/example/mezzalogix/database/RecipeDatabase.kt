package com.example.mezzalogix.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mezzalogix.dao.RecipeDAO
import com.example.mezzalogix.entity.RecipeEntity

@Database(entities = [RecipeEntity::class], version = 1)
abstract class RecipeDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDAO
}