package com.example.dealo.data.model

import android.util.Log
import com.example.dealo.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

class DealRepository(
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


            fun parsePrice(s: String): Double {
                val cleaned = s.replace("[^0-9.]".toRegex(), "")
                return cleaned.toDoubleOrNull() ?: Double.MAX_VALUE
            }

            val dedupedNewDeals = newDeals
                .groupBy { it.title.trim().lowercase(Locale.ROOT) }
                .mapNotNull { (_, list) ->
                    list.minByOrNull { parsePrice(it.salePrice) }
                }

            cachedDeals.addAll(dedupedNewDeals)
            currentPage.addAndGet(pagesPerBatch)

            Log.d("DealRepository", "Loaded ${dedupedNewDeals.size} new deals (deduped), total cache: ${cachedDeals.size}")
            Log.d("DealRepository", "Current page is now ${currentPage.get()}")
            Log.d("DealRepository", "${newDeals[0]}")

            return@withContext dedupedNewDeals
        }
    }

    suspend fun getActiveStores(): List<Store> {
        return try {
            api.getStores().filter { it.active != 0 }
        } catch (e: Exception) {
            Log.e("DealRepository", "Error fetching stores: ${e.message}")
            emptyList()
        }
    }

    fun resetPaging() {
        Log.d("DealRepository", "Manual paging reset")
        currentPage.set(0)
        cachedDeals.clear()
    }
}
