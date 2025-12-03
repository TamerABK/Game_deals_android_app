package com.example.dealo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dealo.data.model.FavoriteGame

@Dao
interface FavoriteGameDao {
    @Query("SELECT * FROM favoriteGames")
    suspend fun getAllFavorites(): List<FavoriteGame>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteGame)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteGame)

    @Query("SELECT EXISTS(SELECT 1 FROM favoriteGames WHERE id = :id)")
    suspend fun isFavorite(id: String): Boolean
}