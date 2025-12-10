package com.example.dealo.data.model

import android.util.Log
import com.example.dealo.data.local.AppDatabase
import com.example.dealo.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

class DealRepository(
    private val db: AppDatabase,
    private val api: ApiService,
    private val pageSize: Int = 60,
    private val pagesPerBatch: Int = 4 // how many pages to fetch each call
) {
    private val currentPage = AtomicInteger(0)
    private val cachedDeals = CopyOnWriteArrayList<GameDeal>()

    suspend fun getDeals(storeId: String?, reset: Boolean = false): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            if (reset) {
                Log.d("DealRepository", "Resetting cached deals")
                currentPage.set(0)
                cachedDeals.clear()
            }

            val newDeals = mutableListOf<GameDeal>()

            repeat(pagesPerBatch) { i ->
                val pageToFetch = currentPage.get() + i
                Log.d("DealRepository", "Fetching page $pageToFetch from API")

                try {
                    val deals = api.getAllDeals(
                        storeId = storeId,
                        pageNumber = pageToFetch,
                    )

                    if (deals.isEmpty()) {
                        Log.d("DealRepository", "No more deals at page $pageToFetch")
                        return@withContext newDeals
                    }

                    newDeals.addAll(deals)
                } catch (e: Exception) {
                    Log.e("DealRepository", "Error fetching page $pageToFetch: ${e.message}")
                    return@withContext emptyList()
                }
            }

            val dedupedNewDeals = dedupeDeals(newDeals)

            cachedDeals.addAll(dedupedNewDeals)
            currentPage.addAndGet(pagesPerBatch)

            Log.d("DealRepository", "Loaded ${dedupedNewDeals.size} new deals (deduped), total cache: ${cachedDeals.size}")
            Log.d("DealRepository", "Current page is now ${currentPage.get()}")
            Log.d("DealRepository", "${newDeals[0]}")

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

    suspend fun getCachedDeals(): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val cached = db.dealDao().getAllDeals()
            Log.d("DealRepository", "Retrieved ${cached.size} cached deals from database")
            return@withContext cached
        }
    }

    suspend fun getCachedDealsByStore(storeId: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val cached = db.dealDao().getDealsByStore(storeId)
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

    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            Log.d("DealRepository", "Clearing deal cache")
            db.dealDao().clearTable()
            cachedDeals.clear()
            currentPage.set(0)
        }
    }

    suspend fun searchCachedDeals(query: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            val filtered = cachedDeals.filter {
                it.title.contains(query, ignoreCase = true)
            }
            Log.d("DealRepository", "Found ${filtered.size} cached deals matching query \"$query\"")
            return@withContext filtered
        }
    }

    suspend fun searchByTitle(title: String): List<GameDeal> {
        return withContext(Dispatchers.IO) {
            try {
                val deals = api.searchGames(title = title)
                Log.d("DealRepository", "Found ${deals.size} deals from API matching title \"$title\"")
                val dedupedNewDeals = dedupeDeals(deals)
                cachedDeals.addAll(dedupedNewDeals)
                db.dealDao().insertDeals(dedupedNewDeals)
                return@withContext dedupedNewDeals
            } catch (e: Exception) {
                Log.e("DealRepository", "Error searching deals by title \"$title\": ${e.message}")
                return@withContext emptyList()
            }
        }
    }

    fun resetPaging() {
        Log.d("DealRepository", "Manual paging reset")
        currentPage.set(0)
        cachedDeals.clear()
    }
}

fun dedupeDeals(deals: List<GameDeal>): List<GameDeal> {
    if (deals.isEmpty()) return emptyList()

    fun parsePrice(s: String): Double {
        val cleaned = s.replace("[^0-9.]".toRegex(), "")
        return cleaned.toDoubleOrNull() ?: Double.MAX_VALUE
    }

    return deals
        .groupBy { it.title.trim().lowercase(Locale.ROOT) }
        .mapNotNull { (_, list) ->
            list.minByOrNull { parsePrice(it.salePrice) }
        }
}
