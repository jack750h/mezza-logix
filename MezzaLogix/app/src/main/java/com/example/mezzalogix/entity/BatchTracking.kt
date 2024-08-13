package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "BatchTracking")
data class BatchTracking(
    @SerializedName("BatchNumber") @ColumnInfo("BatchNumber") @PrimaryKey(autoGenerate = false) var batchNumber: String,
    @SerializedName("ProductID") @ColumnInfo("ProductID") var productID: Int,
    @SerializedName("ProductionQty") @ColumnInfo("ProductionQty") @Transient var productionQty: Int,
    @SerializedName("RecipeID") @ColumnInfo("RecipeID") @Transient var recipeID: Int,
    @SerializedName("FinishedScanning") @ColumnInfo("FinishedScanning") var finishedScanning: Boolean,
    @SerializedName("FinishedPackaging") @ColumnInfo("FinishedPackaging") var finishedPackaging: Boolean,
    @SerializedName("StartDateTime") @ColumnInfo("StartDateTime") var startDateTime: String,
    @SerializedName("EndDateTime") @ColumnInfo("EndDateTime") var endDateTime: String,
    @SerializedName("Sent") @ColumnInfo("Sent") @Transient var sent: Boolean
)
