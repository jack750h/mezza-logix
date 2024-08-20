package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.RecipeEntity

@Dao
interface RecipeDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertRecipe(recipe: RecipeEntity): Long

    @Update
    fun updateRecipe(recipe: RecipeEntity)

    @Query("SELECT * FROM Recipe")
    fun getRecipes(): List<RecipeEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM Recipe WHERE RecipeID = :recipeId)")
    fun recipeExists(recipeId: Int): Boolean

    @Query("SELECT BaseQuantity FROM Recipe WHERE RecipeID = :recipeId")
    fun getRecipeBaseQuantity(recipeId: Int): Int

    @Query("SELECT * FROM Recipe WHERE RecipeID = :recipeId")
    fun getRecipeById(recipeId: Int): RecipeEntity?

    @Query("DELETE FROM Recipe")
    fun deleteAll()
}