package com.example.dealo.data.model

import com.google.gson.annotations.SerializedName

data class Store(
    @SerializedName("storeID") val storeID: String,
    @SerializedName("storeName") val storeName: String,
    @SerializedName("isActive") val active: Int,
    val images: StoreImages
)
