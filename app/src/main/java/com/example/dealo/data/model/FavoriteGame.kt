package com.example.dealo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoriteGames", primaryKeys = ["id", "title"])
data class FavoriteGame(
    val id: String,
    val title: String,
    val addedAt: Long = System.currentTimeMillis()
)