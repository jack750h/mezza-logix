package com.example.mezzalogix.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mezzalogix.entity.ClientEntity

@Dao
interface ClientDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertClient(client: ClientEntity): Long

    @Update
    fun updateClient(client: ClientEntity)

    @Query("DELETE FROM Client WHERE ClientID = :clientID")
    fun deleteClient(clientID: Int)

    @Query("SELECT * FROM Client")
    fun getClients(): List<ClientEntity>

    @Query("DELETE FROM Client")
    fun deleteAll()

    @Query("SELECT ClientName FROM Client WHERE ClientID = :clientID")
    suspend fun getClientName(clientID: Int): String
}