package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Recipe")
data class RecipeEntity (
    @SerializedName("RecipeID") @ColumnInfo("RecipeID") @PrimaryKey(autoGenerate = false) var recipeID: Int,
    @SerializedName("ProductID") @ColumnInfo("ProductID") var productID: Int,
    @SerializedName("ProductName") @ColumnInfo("ProductName") var productName: String,
    @SerializedName("BaseQuantity") @ColumnInfo("BaseQuantity") var baseQuantity: Int
)