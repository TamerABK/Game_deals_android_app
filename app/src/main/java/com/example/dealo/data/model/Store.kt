package com.example.dealo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "activeStores")
data class Store(
    @PrimaryKey val storeID: String,
    val storeName: String,
    val active: Int,
    val images: StoreImages
)
