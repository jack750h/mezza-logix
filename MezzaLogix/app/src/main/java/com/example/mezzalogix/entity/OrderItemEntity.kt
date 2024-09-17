package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "OrderItem")
data class OrderItemEntity(
    @SerializedName("OrderItemID") @ColumnInfo("OrderItemID") @PrimaryKey(autoGenerate = true) var orderItemID: Int,
    @SerializedName("OrderID") @ColumnInfo("OrderID") var orderID: Int,
    @SerializedName("PalletNumber") @ColumnInfo("PalletNumber") var palletNumber: String,
    @SerializedName("RecDateTime") @ColumnInfo("RecDateTime") var recDateTime: String,
    @SerializedName("Sent") @ColumnInfo("Sent") @Transient var sent: Boolean
)