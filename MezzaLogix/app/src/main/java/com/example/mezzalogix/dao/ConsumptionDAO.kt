package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.PalletLocationEntity

@Dao
interface ConsumptionDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertConsumption(consumption: ConsumptionEntity): Long

    @Query("SELECT * FROM Consumption WHERE Sent = 0")
    fun getAllForExport(): List<ConsumptionEntity>

    @Query("UPDATE Consumption SET Sent = 1 WHERE ConsumptionID = :consumptionID")
    suspend fun updateSentStatus(consumptionID: Int)
}