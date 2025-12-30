package com.example.dealo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.ceil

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


fun GameDeal.savingsText(): String {
    val pct = computeSavingsPercentRounded(this.normalPrice, this.salePrice)
    return if (pct > 0) "${pct}%" else ""
}

fun computeSavingsPercentRounded(normalPriceStr: String, salePriceStr: String): Int {
    val normal = parsePriceOrMax(normalPriceStr)
    val sale = parsePriceOrMax(salePriceStr)
    if (normal == Double.MAX_VALUE || sale == Double.MAX_VALUE || normal <= 0.0) return 0
    val percent = ((normal - sale) / normal) * 100.0
    return ceil(percent).toInt().coerceAtLeast(0)
}