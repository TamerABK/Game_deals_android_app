package com.example.dealo.data.model


import kotlin.math.roundToInt

data class DealLookupResponse(
    val gameInfo: GameInfoDto,
    val cheaperStores: List<CheaperStoreDto> = emptyList(),
    val cheapestPrice: CheapestPriceDto? = null
)

data class GameInfoDto(
    val storeID: String,
    val gameID: String,
    val name: String,
    val steamAppID: String?,
    val salePrice: String?,
    val retailPrice: String?,
    val steamRatingText: String?,
    val steamRatingPercent: String?,
    val steamRatingCount: String?,
    val metacriticScore: String?,
    val metacriticLink: String?,
    val releaseDate: Long?,
    val publisher: String?,
    val steamworks: String?,
    val thumb: String?
)

data class CheaperStoreDto(
    val dealID: String,
    val storeID: String,
    val salePrice: String,
    val retailPrice: String
)

data class CheapestPriceDto(
    val price: String,
    val date: Long
)

private fun parseDoubleSafe(s: String?): Double = s?.replace(",", "")?.toDoubleOrNull() ?: 0.0

private fun computeSavingsPercent(normal: String?, sale: String?): String {
    val n = parseDoubleSafe(normal)
    val s = parseDoubleSafe(sale)
    if (n <= 0.0) return "0"
    val pct = ((n - s) / n * 100).roundToInt()
    return pct.coerceAtLeast(0).toString()
}


fun DealLookupResponse.toGameDeals(): List<GameDeal> {
    val list = mutableListOf<GameDeal>()
    val gi = gameInfo
    val internalName = gi.name.ifBlank { gi.gameID }

    val primarySale = gi.salePrice ?: gi.retailPrice ?: "0"
    val primaryNormal = gi.retailPrice ?: primarySale
    val primaryIsOnSale = if (parseDoubleSafe(primarySale) < parseDoubleSafe(primaryNormal)) "1" else "0"
    val primarySavings = computeSavingsPercent(primaryNormal, primarySale)
    val primaryDealID = "${gi.gameID}_${gi.storeID}"

    list += GameDeal(
        internalName = internalName,
        dealID = primaryDealID,
        title = gi.name,
        metacriticLink = gi.metacriticLink,
        storeID = gi.storeID,
        gameID = gi.gameID,
        salePrice = primarySale,
        normalPrice = primaryNormal,
        isOnSale = primaryIsOnSale,
        savings = primarySavings,
        metacriticScore = gi.metacriticScore,
        steamRatingText = gi.steamRatingText,
        steamRatingPercent = gi.steamRatingPercent,
        steamRatingCount = gi.steamRatingCount,
        steamAppID = gi.steamAppID,
        releaseDate = gi.releaseDate ?: 0L,
        lastChange = cheapestPrice?.date ?: (System.currentTimeMillis() / 1000),
        dealRating = "",
        thumb = gi.thumb ?: ""
    )


    cheaperStores.forEach { cs ->
        val sale = cs.salePrice
        val normal = cs.retailPrice
        val isOnSale = if (parseDoubleSafe(sale) < parseDoubleSafe(normal)) "1" else "0"
        val savings = computeSavingsPercent(normal, sale)

        list += GameDeal(
            internalName = internalName,
            dealID = cs.dealID,
            title = gi.name,
            metacriticLink = gi.metacriticLink,
            storeID = cs.storeID,
            gameID = gi.gameID,
            salePrice = sale,
            normalPrice = normal,
            isOnSale = isOnSale,
            savings = savings,
            metacriticScore = gi.metacriticScore,
            steamRatingText = gi.steamRatingText,
            steamRatingPercent = gi.steamRatingPercent,
            steamRatingCount = gi.steamRatingCount,
            steamAppID = gi.steamAppID,
            releaseDate = gi.releaseDate ?: 0L,
            lastChange = cheapestPrice?.date ?: (System.currentTimeMillis() / 1000),
            dealRating = "",
            thumb = gi.thumb ?: ""
        )
    }

    return list
}
