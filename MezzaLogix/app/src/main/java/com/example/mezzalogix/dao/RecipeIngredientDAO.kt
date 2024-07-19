package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.RecipeIngredientEntity

@Dao
interface RecipeIngredientDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertRecipeIngredient(recipeIngredient: RecipeIngredientEntity): Long

    @Update
    fun updateRecipeIngredient(recipeIngredient: RecipeIngredientEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM RecipeIngredients WHERE RecipeID = :recipeId AND RecipeIngredientID = :ingredientId)")
    fun recipeIngredientExists(recipeId: Int, ingredientId: Int): Boolean

    @Query("SELECT * FROM RecipeIngredients WHERE RecipeID = :recipeId AND RecipeIngredientID = :ingredientId")
    fun getRecipeIngredient(recipeId: Int, ingredientId: Int): RecipeIngredientEntity?

    @Query("SELECT * FROM RecipeIngredients WHERE RecipeID = :recipeID")
    fun getRecipeIngredients(recipeID: Int): List<RecipeIngredientEntity>

    @Query("SELECT * FROM RecipeIngredients")
    fun getAllRecipeIngredients(): List<RecipeIngredientEntity>

    @Query("DELETE FROM RecipeIngredients WHERE RecipeIngredientID = :recipeIngredientID")
    fun deleteRecipeIngredient(recipeIngredientID: Int): Void
}