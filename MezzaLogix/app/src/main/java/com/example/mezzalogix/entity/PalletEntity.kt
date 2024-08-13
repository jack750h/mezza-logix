package com.example.mezzalogix.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Pallet")
data class PalletEntity (
    @SerializedName("PalletNumber") @ColumnInfo("PalletNumber") @PrimaryKey(autoGenerate = false) var palletNumber: String,
    @SerializedName("LotNumber") @ColumnInfo("LotNumber") var lotNumber: String,
    @SerializedName("SupplierID") @ColumnInfo("SupplierID") var supplierID: Int,
    @SerializedName("ProductID") @ColumnInfo("ProductID") var productID: Int,
    @SerializedName("CaseQuantity") @ColumnInfo("CaseQuantity") var caseQuantity: Int,
    @SerializedName("UnitsPerCase") @ColumnInfo("UnitsPerCase") var unitsPerCase: Int,
    @SerializedName("UnitQuantity") @ColumnInfo("UnitQuantity") var unitQuantity: Int,
    @SerializedName("GrossWeight") @ColumnInfo("GrossWeight") var grossWeight: Double,
    @SerializedName("TareWeight") @ColumnInfo("TareWeight") var tareWeight: Double,
    @SerializedName("NetWeight") @ColumnInfo("NetWeight") var netWeight: Double,
    @SerializedName("Unit") @ColumnInfo("Unit") var unit: String,
    @SerializedName("PalletStatus") @ColumnInfo("PalletStatus") var palletStatus: Int,
    @SerializedName("RecordDateTime") @ColumnInfo("RecordDateTime") var recordDateTime: String,
    @SerializedName("InsertDateTime") @ColumnInfo("InsertDateTime") var insertDateTime: String,
    @SerializedName("DeviceID") @ColumnInfo("DeviceID") var deviceID: Int
)