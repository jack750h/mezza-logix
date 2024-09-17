package com.example.mezzalogix.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mezzalogix.dao.BatchTrackingDAO
import com.example.mezzalogix.dao.ClientDAO
import com.example.mezzalogix.dao.ConsumptionDAO
import com.example.mezzalogix.dao.OrderDAO
import com.example.mezzalogix.dao.OrderItemDAO
import com.example.mezzalogix.dao.PalletDAO
import com.example.mezzalogix.dao.PalletLocationDAO
import com.example.mezzalogix.dao.RecipeDAO
import com.example.mezzalogix.dao.RecipeIngredientDAO
import com.example.mezzalogix.entity.BatchTracking
import com.example.mezzalogix.entity.ClientEntity
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.OrderEntity
import com.example.mezzalogix.entity.OrderItemEntity
import com.example.mezzalogix.entity.PalletEntity
import com.example.mezzalogix.entity.PalletLocationEntity
import com.example.mezzalogix.entity.RecipeEntity
import com.example.mezzalogix.entity.RecipeIngredientEntity

@Database(
    entities = [
        PalletEntity::class,
        PalletLocationEntity::class,
        RecipeEntity::class,
        RecipeIngredientEntity::class,
        BatchTracking::class,
        ConsumptionEntity::class,
        ClientEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 13,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun palletDao(): PalletDAO
    abstract fun palletLocationDao(): PalletLocationDAO
    abstract fun recipeDao(): RecipeDAO
    abstract fun recipeIngredientDao(): RecipeIngredientDAO
    abstract fun batchTrackingDao(): BatchTrackingDAO
    abstract fun consumptionDao(): ConsumptionDAO
    abstract fun clientDao(): ClientDAO
    abstract fun orderDao(): OrderDAO
    abstract fun orderItemDao(): OrderItemDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}