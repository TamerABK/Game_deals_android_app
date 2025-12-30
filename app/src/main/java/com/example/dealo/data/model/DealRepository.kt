package com.example.dealo.data.model

import android.util.Log
import com.example.dealo.data.local.AppDatabase
import com.example.dealo.data.remote.ApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.ceil

class DealRepository(
    private val db: AppDatabase,
    private val api: ApiService,
    private val pageSize: Int = 60,
    private val pagesPerBatch: Int = 4 // how many pages to fetch each call
) {
    private val currentPageMap = ConcurrentHashMap<String, AtomicInteger>()
    private val cachedDealsMap = ConcurrentHashMap<String, CopyOnWriteArrayList<GameDeal>>()

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private fun storeKey(storeId: String?): String = storeId ?: "ALL"

    suspend fun getDeals(storeId: String?, reset: Boolean = false): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val key = storeKey(storeId)
            val pageCounter = currentPageMap.computeIfAbsent(key) { AtomicInteger(0) }
            val cachedDeals = cachedDealsMap.computeIfAbsent(key) { CopyOnWriteArrayList() }

            if (reset) {
                Log.d("DealRepository", "Resetting cached deals for store $key")
                pageCounter.set(0)
                cachedDeals.clear()
            }

            val newDeals = mutableListOf<GameDeal>()

            repeat(pagesPerBatch) { i ->
                val pageToFetch = pageCounter.get() + i
                Log.d("DealRepository", "Fetching page $pageToFetch from API for store $key")

                try {
                    val deals = api.getAllDeals(
                        storeId = storeId,
                        pageNumber = pageToFetch,
                    )

                    if (deals.isEmpty()) {
                        Log.d("DealRepository", "No more deals at page $pageToFetch for store $key")
                        return@withContext newDeals
                    }

                    newDeals.addAll(deals)
                } catch (e: Exception) {
                    Log.e("DealRepository", "Error fetching page $pageToFetch for store $key: ${e.message}")
                    return@withContext emptyList()
                }
            }

            val dedupedNewDeals = dedupeDeals(newDeals)

            cachedDeals.addAll(dedupedNewDeals)
            pageCounter.addAndGet(pagesPerBatch)

            Log.d("DealRepository", "Loaded ${dedupedNewDeals.size} new deals (deduped) for store $key, total cache: ${cachedDeals.size}")
            Log.d("DealRepository", "Current page for store $key is now ${pageCounter.get()}")

            db.dealDao().insertDeals(dedupedNewDeals)

            return@withContext dedupedNewDeals
        }
    }

    suspend fun getActiveStores(): List<Store> {
        return withContext(Dispatchers.IO){
            try {
                val stores= api.getStores().filter { it.isActive != 0 }
                db.storeDao().insertStores(stores)
                return@withContext stores
            } catch (e: Exception) {
                Log.e("DealRepository", "Error fetching stores: ${e.message}")
                emptyList()
            }
        }
    }

    suspend fun getCachedDealsByStore(storeId: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val cached = db.dealDao().getDealsByStore(storeId)
            if (cached.isEmpty()) {
                val newDeals = getDeals(storeId = storeId, reset = false)
                return@withContext newDeals
            }
            Log.d("DealRepository", "Retrieved ${cached.size} cached deals for store $storeId from database")
            return@withContext cached
        }
    }

    suspend fun getCachedStores(): List<Store> {
        return withContext(Dispatchers.IO) {
            val cached = db.storeDao().getAllStores()
            Log.d("DealRepository", "Retrieved ${cached.size} cached stores from database")
            return@withContext cached
        }
    }

    suspend fun clearCache(storeId: String? = null) {
        withContext(Dispatchers.IO) {
            if (storeId == null) {
                Log.d("DealRepository", "Clearing all deal caches")
                db.dealDao().clearTable()
                cachedDealsMap.clear()
                currentPageMap.clear()
            } else {
                val key = storeKey(storeId)
                Log.d("DealRepository", "Clearing deal cache for store $key")
                cachedDealsMap[key]?.clear()
                currentPageMap[key]?.set(0)
            }
        }
    }

    suspend fun searchCachedDeals(query: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val allCached = cachedDealsMap.values.flatMap { it.toList() }
            val filtered = allCached.filter {
                it.title.contains(query, ignoreCase = true)
            }
            Log.d("DealRepository", "Found ${filtered.size} cached deals matching query \"$query\" across all stores")
            return@withContext filtered
        }
    }


    suspend fun searchByTitle(title: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            try {
                val deals = api.searchGames(title = title)
                Log.d("DealRepository", "Found ${deals.size} deals from API matching title \"$title\"")
                val dedupedNewDeals = dedupeDeals(deals)

                val allKey = storeKey(null)
                val cachedDeals = cachedDealsMap.computeIfAbsent(allKey) { CopyOnWriteArrayList() }
                cachedDeals.addAll(dedupedNewDeals)
                db.dealDao().insertDeals(dedupedNewDeals)
                return@withContext dedupedNewDeals
            } catch (e: Exception) {
                Log.e("DealRepository", "Error searching deals by title \"$title\": ${e.message}")
                return@withContext emptyList()
            }
        }
    }


    private fun parseGetByIdsResponse(body: ResponseBody): List<GameDeal> {
        val raw = try {
            body.string()
        } catch (e: Exception) {
            Log.e("DealRepository", "Failed to read response body: ${e.message}")
            return emptyList()
        }

        Log.d("DealRepository", "getByIds raw JSON: $raw")

        try {
            val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
            val listType = Types.newParameterizedType(List::class.java, mapType)
            val listAdapter = moshi.adapter<List<Map<String, Any>>>(listType)
            val items = listAdapter.fromJson(raw) ?: emptyList()

            val mapAdapter = moshi.adapter<Map<String, Any>>(mapType)
            val lookupAdapter = moshi.adapter(DealLookupResponse::class.java)
            val gameDealAdapter = moshi.adapter(GameDeal::class.java)

            val result = mutableListOf<GameDeal>()

            for (item in items) {
                try {
                    val elementJson = mapAdapter.toJson(item)
                    if (item.containsKey("gameInfo")) {
                        val lookup = try { lookupAdapter.fromJson(elementJson) } catch (_: Exception) { null }
                        if (lookup != null) {
                            result.addAll(lookup.toGameDeals())
                            continue
                        }
                    }

                    val gd = try { gameDealAdapter.fromJson(elementJson) } catch (_: Exception) { null }
                    if (gd != null) result.add(gd)
                } catch (e: Exception) {
                    Log.w("DealRepository", "Failed to parse element: ${e.message}")
                }
            }

            return result
        } catch (e: Exception) {
            Log.e("DealRepository", "Error parsing getByIds JSON: ${e.message}")
            return emptyList()
        }
    }

    suspend fun addOrRemoveFromFavorite(deal: GameDeal): List<GameDeal> {
        return withContext(Dispatchers.IO) {

            val isFavorite = db.favoriteGameDao().isFavorite(deal.dealID)
            if (isFavorite) {
                Log.d("DealRepository", "Removing deal ${deal.dealID} from favorites")
                db.favoriteGameDao().removeFavorite(deal.dealID)
            } else {
                db.favoriteGameDao().addFavorite(FavoriteGame(
                    id = deal.dealID,
                    title = deal.title
                ))
            }

            val favorites = db.favoriteGameDao().getAllFavorites()
            Log.d("DealRepository", "Total favorite games now: ${favorites.size}")

            Log.d("DealRepository", "Favorite game IDs: ${favorites.joinToString(",") { it.id }}")

            if (favorites.isEmpty()) return@withContext emptyList()

            val collected = mutableListOf<GameDeal>()
            for (fav in favorites) {
                try {
                    val body = api.getByIds(ids = fav.id, title = fav.title)
                    body.use { responseBody ->
                        collected.addAll(parseGetByIdsResponse(responseBody))
                    }
                } catch (e: Exception) {
                    Log.e("DealRepository", "Error fetching favorite id ${fav.id}: ${e.message}")
                }
            }

            val updatedDeals = dedupeDeals(collected)
            db.dealDao().insertDeals(updatedDeals)
            return@withContext updatedDeals
        }
    }

    suspend fun getFavorites(): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val favorites = db.favoriteGameDao().getAllFavorites()
            Log.d("DealRepository", "Retrieved ${favorites.size} favorite games from database")

            Log.d("DealRepository", "Favorite game IDs: ${favorites.joinToString(",") { it.id }}")
            if (favorites.isEmpty()) {
                return@withContext emptyList()
            }

            val collected = mutableListOf<GameDeal>()
            for (fav in favorites) {
                try {
                    val body = api.getByIds(ids = fav.id, title = fav.title)
                    body.use { responseBody ->
                        collected.addAll(parseGetByIdsResponse(responseBody))
                    }
                } catch (e: Exception) {
                    Log.e("DealRepository", "Error fetching favorite id ${fav.id}: ${e.message}")
                }
            }

            val favoriteDeals = dedupeDeals(collected)
            db.dealDao().insertDeals(favoriteDeals)
            Log.d("DealRepository", "Fetched ${favoriteDeals.size} favorite deals from API")
            return@withContext favoriteDeals
        }
    }


    suspend fun getFavoritesFromDb(): List<FavoriteGame> {
        return withContext(Dispatchers.IO) {
            val favorites = db.favoriteGameDao().getAllFavorites()
            Log.d("DealRepository", "Retrieved ${favorites.size} favorite games from database")
            return@withContext favorites
        }
    }



}


fun parsePriceOrMax(s: String): Double {
    val cleaned = s.replace("[^0-9.]".toRegex(), "")
    return cleaned.toDoubleOrNull() ?: Double.MAX_VALUE
}

fun dedupeDeals(deals: List<GameDeal>): List<GameDeal> {
    if (deals.isEmpty()) return emptyList()

    return deals.groupBy { it.title.trim().lowercase(Locale.ROOT) }
        .mapNotNull { (_, list) ->
            list.minByOrNull { parsePriceOrMax(it.salePrice) }
        }
}



