package com.example.dealo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "storeImages")
data class StoreImages(
    @PrimaryKey val storeID: String,
    val banner: String,
    val icon: String,
    val logo: String
)
