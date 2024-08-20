package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mezzalogix.entity.PalletLocationEntity

@Dao
interface PalletLocationDAO {
    @Query("INSERT INTO PalletLocation(PalletNumber, LocationID, ScanDateTime, DeleteFlag, DeleteReason, Sent) VALUES (:palletNumber, :locationID, :scanDateTime, 0, '', 0)")
    suspend fun insertPalletLocation(palletNumber: String, locationID: Int, scanDateTime: String)

    @Query("INSERT INTO PalletLocation(PalletNumber, LocationID, ScanDateTime, DeleteFlag, DeleteReason, Sent) VALUES (:palletNumber, :locationID, :scanDateTime, 0, '', 1)")
    suspend fun insertAPIPalletLocation(palletNumber: String, locationID: Int, scanDateTime: String)

    @Query("INSERT INTO PalletLocation(PalletNumber, LocationID, ScanDateTime, DeleteFlag, DeleteReason, Sent) VALUES (:palletNumber, :locationID, :scanDateTime, 1, :deleteReason, 0)")
    suspend fun insertDeletedPalletLocation(palletNumber: String, locationID: Int, scanDateTime: String, deleteReason: String)

    @Query("SELECT COUNT(*) FROM PalletLocation WHERE PalletNumber = :palletNumber")
    suspend fun palletExists(palletNumber: String): Int

    @Query("UPDATE PalletLocation SET DeleteFlag = 1, DeleteReason = :deleteReason, ScanDateTime = :scanDateTime, Sent = 0 WHERE PalletNumber = :palletNumber")
    suspend fun updatePalletLocationForRemoval(palletNumber: String, deleteReason: String, scanDateTime: String)

    @Query("UPDATE PalletLocation SET LocationID = :locationID, ScanDateTime = :scanDateTime, Sent = 0 WHERE PalletNumber = :palletNumber")
    suspend fun updatePalletLocationForMove(palletNumber: String, locationID: Int, scanDateTime: String)

    @Query("SELECT COUNT(*) FROM PalletLocation WHERE PalletNumber = :palletNumber")
    suspend fun doesPalletExist(palletNumber: String): Int

    @Query("SELECT * FROM PalletLocation")
    fun getAllInventory(): List<PalletLocationEntity>

    @Query("SELECT * FROM PalletLocation WHERE Sent = 0")
    fun getAllForExport(): List<PalletLocationEntity>

    @Query("UPDATE PalletLocation SET Sent = 1 WHERE PalletLocationID = :palletLocationID")
    suspend fun updateSentStatus(palletLocationID: Int)

    @Query("SELECT * FROM PalletLocation WHERE PalletNumber = :palletNumber")
    suspend fun getLocationForPallet(palletNumber: String): PalletLocationEntity
}