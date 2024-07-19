package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "PalletLocation")
data class PalletLocationEntity (
    @SerializedName("PalletLocationID") @ColumnInfo("PalletLocationID") @PrimaryKey(autoGenerate = true) var palletLocationID: Int,
    @SerializedName("PalletNumber") @ColumnInfo("PalletNumber") var palletNumber: String,
    @SerializedName("LocationID") @ColumnInfo("LocationID") var locationID: Int,
    @SerializedName("ScanDateTime") @ColumnInfo("ScanDateTime") var scanDateTime: String,
    @SerializedName("DeleteFlag") @ColumnInfo("DeleteFlag") var deleteFlag: Boolean,
    @SerializedName("DeleteReason") @ColumnInfo("DeleteReason") var deleteReason: String,
    @SerializedName("Sent") @ColumnInfo("Sent") @Transient var sent: Boolean
)