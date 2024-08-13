package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.BatchTracking
import com.example.mezzalogix.entity.PalletLocationEntity

@Dao
interface BatchTrackingDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertBatch(batch: BatchTracking): Long

    @Update
    fun updateBatch(batch: BatchTracking)

    @Query("SELECT EXISTS(SELECT 1 FROM BatchTracking WHERE BatchNumber = :batchNumber)")
    fun batchExists(batchNumber: String): Boolean

    @Query("SELECT * FROM BatchTracking WHERE BatchNumber = :batchNumber")
    fun getBatchByNumber(batchNumber: String): BatchTracking?

    @Query("SELECT * FROM BatchTracking WHERE Sent = 0")
    fun getAllForExport(): List<BatchTracking>

    @Query("SELECT * FROM BatchTracking WHERE FinishedScanning = 0")
    fun getUnfinished(): List<BatchTracking>

    @Query("UPDATE BatchTracking SET FinishedScanning = 1 WHERE BatchNumber = :batchNumber")
    suspend fun updateScanningStatus(batchNumber: String)

    @Query("UPDATE BatchTracking SET Sent = 1 WHERE BatchNumber = :batchNumber")
    suspend fun updateSentStatus(batchNumber: String)
}