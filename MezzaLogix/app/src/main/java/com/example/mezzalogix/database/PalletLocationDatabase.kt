package com.example.mezzalogix.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mezzalogix.dao.PalletLocationDAO
import com.example.mezzalogix.entity.PalletLocationEntity

@Database(entities = [PalletLocationEntity::class], version = 2)
abstract class PalletLocationDatabase : RoomDatabase() {
    abstract fun palletLocationDao(): PalletLocationDAO
}