package com.example.dealo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deals", primaryKeys = ["internalName", "dealID"])
data class GameDeal(
    val internalName: String,
    val dealID: String,
    val title: String,
    val metacriticLink: String? = null,
    val storeID: String,
    val gameID: String,
    val salePrice: String,
    val normalPrice: String,
    val isOnSale: String,
    val savings: String,
    val metacriticScore: String? = null,
    val steamRatingText: String? = null,
    val steamRatingPercent: String? = null,
    val steamRatingCount: String? = null,
    val steamAppID: String? = null,
    val releaseDate: Long,
    val lastChange: Long,
    val dealRating: String,
    val thumb: String
)