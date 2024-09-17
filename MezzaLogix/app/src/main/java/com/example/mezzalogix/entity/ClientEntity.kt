package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Client")
data class ClientEntity(
    @SerializedName("ClientID") @ColumnInfo("ClientID") @PrimaryKey(autoGenerate = false) var clientID: Int,
    @SerializedName("ClientName") @ColumnInfo("ClientName") var clientName: String
)
