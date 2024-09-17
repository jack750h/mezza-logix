package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.OrderItemEntity

@Dao
interface OrderItemDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrderItem(client: OrderItemEntity): Long

    @Update
    fun updateOrderItem(client: OrderItemEntity)

    @Query("SELECT * FROM OrderItem WHERE OrderID = :orderID")
    fun getOrderItems(orderID: Int): List<OrderItemEntity>

    @Query("SELECT COUNT(*) FROM OrderItem WHERE PalletNumber = :palletNumber")
    fun doesPalletExist(palletNumber: String): Int

    @Query("SELECT * FROM OrderItem WHERE Sent = 0")
    fun getAllForExport(): List<OrderItemEntity>

    @Query("UPDATE OrderItem SET Sent = 1 WHERE OrderItemID = :orderItemID")
    fun updateSentStatus(orderItemID: Int)
}