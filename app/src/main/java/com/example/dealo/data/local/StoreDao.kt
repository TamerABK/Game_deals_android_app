package com.example.dealo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dealo.data.model.Store

@Dao
interface StoreDao {
    @Query("SELECT * FROM activeStores")
    suspend fun getAllStores(): List<Store>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(store: List<Store>)
}