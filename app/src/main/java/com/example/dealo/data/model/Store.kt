package com.example.dealo.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "activeStores")
data class Store(
    @PrimaryKey val storeID: String,
    val storeName: String,
    val isActive: Int,
    @Embedded(prefix = "img_") val images: StoreImages
)
