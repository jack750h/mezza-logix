package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Order")
data class OrderEntity(
    @SerializedName("OrderID") @ColumnInfo("OrderID") @PrimaryKey(autoGenerate = false) var orderID: Int,
    @SerializedName("ClientID") @ColumnInfo("ClientID") var clientID: Int,
    @SerializedName("TrailerNumber") @ColumnInfo("TrailerNumber") var trailerNumber: String,
    @SerializedName("RecDateTime") @ColumnInfo("RecDateTime") var recDateTime: String,
    @SerializedName("Complete") @ColumnInfo("Complete") @Transient var complete: Boolean,
    @SerializedName("Sent") @ColumnInfo("Sent") @Transient var sent: Boolean
)