package com.example.dealo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.Store
import com.example.dealo.data.model.StoreImages
import com.example.dealo.data.model.FavoriteGame

@Database(
    entities = [GameDeal::class, Store::class, FavoriteGame::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dealDao(): DealDao
    abstract fun storeDao(): StoreDao
    abstract fun favoriteGameDao(): FavoriteGameDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dealo.db"
                ).build().also { INSTANCE = it }
            }
    }
}
