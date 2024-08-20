package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.PalletEntity

@Dao
interface PalletDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPallet(pallet: PalletEntity): Long

    @Update
    fun updatePallet(pallet: PalletEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM Pallet WHERE PalletNumber = :palletNumber)")
    fun palletExists(palletNumber: String): Boolean

    @Query("SELECT * FROM Pallet WHERE PalletNumber = :palletNumber")
    fun getPalletByNumber(palletNumber: String): PalletEntity?

    @Query("SELECT * FROM Pallet WHERE ProductID = :productID ORDER BY InsertDateTime DESC")
    fun getPalletsForProduct(productID: Int): List<PalletEntity>
}