package com.example.mezzalogix.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mezzalogix.dao.PalletDAO
import com.example.mezzalogix.entity.PalletEntity

@Database(entities = [PalletEntity::class], version = 1)
abstract class PalletDatabase : RoomDatabase() {
    abstract fun palletDao(): PalletDAO
}