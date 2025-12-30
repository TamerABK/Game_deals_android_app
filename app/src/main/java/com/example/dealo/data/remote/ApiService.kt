package com.example.dealo.data.remote

import com.example.dealo.data.model.DealLookupResponse
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.Store
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("deals")
    suspend fun getAllDeals(
        @Query("storeID") storeId: String? = null,
        @Query("pageNumber") pageNumber: Int? = null,
        @Query("onSale") onSale: Int = 1

    ): List<GameDeal>

    @GET("stores")
    suspend fun getStores(): List<Store>

    @GET("deals")
    suspend fun searchGames(
        @Query("title") title: String,
        @Query("storeID") storeId: String? = "1",
        @Query("limit") limit: Int = 20
    ): List<GameDeal>

    @GET("deals")
    suspend fun getByIds(
        @Query("ids") ids: String,
        @Query("title") title: String
    ): ResponseBody
}