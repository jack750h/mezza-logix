package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "RecipeIngredients")
data class RecipeIngredientEntity (
    @SerializedName("RecipeIngredientID") @ColumnInfo("RecipeIngredientID") @PrimaryKey(autoGenerate = false) var recipeIngredientID: Int,
    @SerializedName("RecipeID") @ColumnInfo("RecipeID") var recipeID: Int,
    @SerializedName("ProductID") @ColumnInfo("ProductID") var productID: Int,
    @SerializedName("Quantity") @ColumnInfo("Quantity") var quantity: Int,
    @SerializedName("UnitID") @ColumnInfo("UnitID") var unitID: Int
)