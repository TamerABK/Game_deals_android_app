package com.example.dealo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dealo.data.model.GameDeal

@Dao
interface DealDao {
    @Query("SELECT * FROM deals")
    suspend fun getAllDeals(): List<GameDeal>

    @Query("SELECT * FROM deals WHERE storeID=:storeId")
    suspend fun getDealsByStore(storeId: String): List<GameDeal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeal(deal: GameDeal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeals(deals: List<GameDeal>)

    @Query("DELETE FROM deals")
    suspend fun clearTable()
}