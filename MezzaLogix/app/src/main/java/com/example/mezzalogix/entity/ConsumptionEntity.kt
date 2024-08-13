package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Consumption")
data class ConsumptionEntity (
    @SerializedName("ConsumptionID") @ColumnInfo("ConsumptionID") @PrimaryKey(autoGenerate = true) var consumptionID: Int,
    @SerializedName("BatchNumber") @ColumnInfo("BatchNumber") var batchNumber: String,
    @SerializedName("ProductID") @ColumnInfo("ProductID") var productID: Int,
    @SerializedName("PalletNumber") @ColumnInfo("PalletNumber") var palletNumber: String,
    //@SerializedName("WasteDescription") @ColumnInfo("WasteDescription") var wasteDescription: String,
    @SerializedName("UnitQuantity") @ColumnInfo("UnitQuantity") var unitQuantity: Double,
    @SerializedName("Unit") @ColumnInfo("Unit") var unit: Int,
    @SerializedName("DateTime") @ColumnInfo("DateTime") var dateTime: String
)