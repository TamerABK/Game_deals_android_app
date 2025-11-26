package com.example.dealo.data.local

import androidx.room.Database
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.Store
import com.example.dealo.data.model.StoreImages

@Database(entities = [GameDeal::class, Store::class, StoreImages::class], version = 1, exportSchema = false)
abstract class Database {
    abstract val DealDao: DealDao,
    abstract val  StoreDao:StoreDao,
    abstract val  StoreImagesDao:StoreImagesDao

}