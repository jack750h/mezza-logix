package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.OrderEntity

@Dao
interface OrderDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrder(order: OrderEntity): Long

    @Update
    fun updateOrder(order: OrderEntity)

    @Query("SELECT COUNT(*) FROM `Order` WHERE OrderID = :orderID")
    fun doesOrderIDExist(orderID: Int): Int

    @Query("SELECT * FROM `Order` WHERE Complete = 0")
    fun getIncompleteOrders(): List<OrderEntity>

    @Query("UPDATE `Order` SET Complete = 1 WHERE OrderID = :orderID")
    fun markOrderComplete(orderID: Int)

    @Query("SELECT * FROM `Order` WHERE Sent = 0 AND Complete = 1")
    fun getAllForExport(): List<OrderEntity>

    @Query("UPDATE `Order` SET Sent = 1 WHERE OrderID = :orderID")
    fun updateSentStatus(orderID: Int)
}